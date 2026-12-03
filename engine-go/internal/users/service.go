// Package users finds, reads, exports and deletes the people who sign in.
package users

import (
	"context"
	"errors"
	"fmt"
	"strings"
	"unicode/utf8"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/kaloy/finankal/engine-go/internal/cache"
	"github.com/kaloy/finankal/engine-go/internal/db"
	"github.com/redis/go-redis/v9"
)

var (
	ErrDisabled    = errors.New("account disabled")
	ErrInvalidUser = errors.New("invalid user")
)

// exportTables is every table; the export takes all rows the connection's user can see.
var exportTables = []string{
	"users", "accounts", "transactions", "entries", "credit_cards", "credit_card_statements", "credit_card_entries",
	"bank_statements", "loans", "loan_charges", "category_rules", "paikot_links",
	"scheduled_transactions", "scheduled_transaction_occurrences",
}

type Service struct {
	db    *pgxpool.Pool
	redis *redis.Client
}

func NewService(db *pgxpool.Pool, redis *redis.Client) *Service {
	return &Service{db: db, redis: redis}
}

type Profile struct {
	Name, Email, StatementName string
}

// Resolve finds the user for an Auth0 subject, creating them on first sign-in. resolve_user is SECURITY DEFINER
// because the engine role can't see or insert users while no user is set.
func (s *Service) Resolve(ctx context.Context, subject, email, name string) (uuid.UUID, error) {
	if subject == "" {
		return uuid.Nil, ErrInvalidUser
	}
	var id uuid.UUID
	var disabled bool
	if err := s.db.QueryRow(ctx, `SELECT user_id, disabled FROM resolve_user($1, $2, $3)`, subject, email, name).Scan(&id, &disabled); err != nil {
		return uuid.Nil, err
	}
	if disabled {
		return uuid.Nil, ErrDisabled
	}
	return id, nil
}

func (s *Service) Profile(ctx context.Context, userID uuid.UUID) (Profile, error) {
	var p Profile
	err := s.db.QueryRow(ctx, `SELECT name, COALESCE(email, ''), COALESCE(statement_name, '') FROM users WHERE id = $1`, userID).
		Scan(&p.Name, &p.Email, &p.StatementName)
	return p, err
}

func (s *Service) SetStatementName(ctx context.Context, userID uuid.UUID, name string) error {
	name = strings.TrimSpace(name)
	if utf8.RuneCountInString(name) > 255 {
		return fmt.Errorf("%w: statement name is longer than 255 characters", ErrInvalidUser)
	}
	tag, err := s.db.Exec(ctx, `UPDATE users SET statement_name = NULLIF($2, '') WHERE id = $1`, userID, name)
	if err != nil {
		return err
	}
	if tag.RowsAffected() == 0 {
		return pgx.ErrNoRows
	}
	return nil
}

// Export returns every row the user owns as JSON keyed by table. It reads whole tables and relies on row-level
// security for the filtering, so it refuses to run unless the connection can't bypass it and is set to this user.
// Both checks run in the exporting transaction, so they describe the very connection that reads.
func (s *Service) Export(ctx context.Context, userID uuid.UUID) ([]byte, error) {
	tx, err := s.db.BeginTx(ctx, pgx.TxOptions{AccessMode: pgx.ReadOnly})
	if err != nil {
		return nil, err
	}
	defer tx.Rollback(ctx)

	if err := db.CheckNoRLSBypass(ctx, tx); err != nil {
		return nil, err
	}
	var current *uuid.UUID
	if err := tx.QueryRow(ctx, `SELECT app_user_id()`).Scan(&current); err != nil {
		return nil, err
	}
	if current == nil || *current != userID {
		return nil, errors.New("export refused: the connection is not set to this user")
	}

	args := make([]string, len(exportTables))
	for i, t := range exportTables {
		args[i] = fmt.Sprintf(`'%s', (SELECT COALESCE(json_agg(t), '[]') FROM %s t)`, t, t)
	}
	var out []byte
	if err := tx.QueryRow(ctx, `SELECT json_build_object(`+strings.Join(args, ", ")+`)`).Scan(&out); err != nil {
		return nil, err
	}
	return out, nil
}

// Delete removes the user; their rows go with them through the foreign keys' cascades.
func (s *Service) Delete(ctx context.Context, userID uuid.UUID) error {
	tx, err := s.db.Begin(ctx)
	if err != nil {
		return err
	}
	defer tx.Rollback(ctx)

	// Read the ids first: afterwards there is nothing left to list, and the cache keys are named after them.
	rows, err := tx.Query(ctx, `SELECT id, EXISTS (SELECT 1 FROM credit_cards c WHERE c.id = accounts.id) FROM accounts WHERE user_id = $1`, userID)
	if err != nil {
		return err
	}
	var accounts, cards []uuid.UUID
	for rows.Next() {
		var id uuid.UUID
		var isCard bool
		if err := rows.Scan(&id, &isCard); err != nil {
			return err
		}
		accounts = append(accounts, id)
		if isCard {
			cards = append(cards, id)
		}
	}
	rows.Close()
	if err := rows.Err(); err != nil {
		return err
	}

	tag, err := tx.Exec(ctx, `DELETE FROM users WHERE id = $1`, userID)
	if err != nil {
		return err
	}
	if tag.RowsAffected() == 0 {
		return pgx.ErrNoRows
	}
	if err := tx.Commit(ctx); err != nil {
		return err
	}

	cache.InvalidateTransaction(ctx, s.redis, userID, accounts...)
	for _, card := range cards {
		cache.InvalidateCreditCard(ctx, s.redis, card, userID, card)
	}
	return nil
}
