// Package testdb gives integration tests their database pools and seed data.
// TEST_DATABASE_URL must be a superuser URL of a throwaway database loaded from db/schema.sql, never real data.
package testdb

import (
	"context"
	"net/url"
	"os"
	"testing"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/kaloy/finankal/engine-go/internal/db"
)

// Pools returns a superuser pool (it bypasses row-level security, for seeding and checks)
// and a pool that runs as finankal_app, like the engine does in production.
func Pools(t *testing.T) (owner, app *pgxpool.Pool) {
	return PoolsMaxConns(t, 0)
}

// PoolsMaxConns is Pools with a cap on the app pool's connections (0 keeps the default).
func PoolsMaxConns(t *testing.T, maxConns int32) (owner, app *pgxpool.Pool) {
	t.Helper()
	raw := os.Getenv("TEST_DATABASE_URL")
	if raw == "" {
		t.Skip("TEST_DATABASE_URL not set")
	}
	ctx := context.Background()

	owner, err := pgxpool.New(ctx, raw)
	if err != nil {
		t.Fatal(err)
	}
	t.Cleanup(owner.Close)

	// The superuser may assume the role; Query/Encode escape the space and keep any existing parameters.
	u, err := url.Parse(raw)
	if err != nil {
		t.Fatal(err)
	}
	q := u.Query()
	q.Set("options", "-c role=finankal_app")
	u.RawQuery = q.Encode()

	cfg, err := db.PoolConfig(u.String())
	if err != nil {
		t.Fatal(err)
	}
	if maxConns > 0 {
		cfg.MaxConns = maxConns
	}
	app, err = pgxpool.NewWithConfig(ctx, cfg)
	if err != nil {
		t.Fatal(err)
	}
	t.Cleanup(app.Close)
	return owner, app
}

// Seeded is one user and the id of a row they own in every table, keyed by table name.
type Seeded struct {
	User uuid.UUID
	IDs  map[string]string
}

// Seed inserts a user with a row in every table. Use the owner pool: it must not be filtered.
func Seed(t *testing.T, owner *pgxpool.Pool) Seeded {
	t.Helper()
	ctx := context.Background()
	s := Seeded{User: uuid.New(), IDs: map[string]string{}}

	// insert runs a statement ending in RETURNING <key>::text and records the key under the table.
	insert := func(table, sql string, args ...any) string {
		t.Helper()
		var id string
		if err := owner.QueryRow(ctx, sql, args...).Scan(&id); err != nil {
			t.Fatalf("seed %s: %v", table, err)
		}
		s.IDs[table] = id
		return id
	}

	insert("users", `INSERT INTO users (id, name, username) VALUES ($1, 'Seed', $2) RETURNING id::text`, s.User, "seed-"+s.User.String())
	account := func(name, typ string) string {
		var id string
		if err := owner.QueryRow(ctx, `INSERT INTO accounts (user_id, name, type) VALUES ($1, $2, $3) RETURNING id::text`, s.User, name, typ).Scan(&id); err != nil {
			t.Fatal(err)
		}
		return id
	}
	bank, expense, card, clearing, loan := account("Bank", "ASSET"), account("Food", "EXPENSE"), account("Card", "CREDIT_CARD"), account("Clearing", "CLEARING"), account("Loan", "LIABILITY")
	s.IDs["accounts"] = bank

	tx := insert("transactions", `INSERT INTO transactions (user_id, description) VALUES ($1, 'lunch') RETURNING id::text`, s.User)
	entry := insert("entries", `INSERT INTO entries (transaction_id, account_id, amount, type) VALUES ($1, $2, 10, 'DEBIT') RETURNING id::text`, tx, bank)
	insert("credit_cards", `INSERT INTO credit_cards (id, clearing_account_id, credit_limit, billing_day, payment_due_days) VALUES ($1, $2, 100, 1, 1) RETURNING id::text`, card, clearing)
	stmt := insert("credit_card_statements", `INSERT INTO credit_card_statements (credit_card_id, start_date, end_date, statement_date, status)
		VALUES ($1, '2026-01-01', '2026-01-31', '2026-01-31', 'OPEN') RETURNING id::text`, card)
	insert("credit_card_entries", `INSERT INTO credit_card_entries (statement_id, entry_id) VALUES ($1, $2) RETURNING statement_id::text`, stmt, entry)
	insert("bank_statements", `INSERT INTO bank_statements (account_id, bank, period_start, period_end, file_sha256)
		VALUES ($1, 'BDO', '2026-01-01', '2026-01-31', $2) RETURNING id::text`, bank, uuid.NewString()+uuid.NewString()[:28])
	insert("loans", `INSERT INTO loans (account_id, booked_on, daily_rate, principal_on, principal, file_sha256)
		VALUES ($1, '2026-01-01', 0, '2026-01-01', 1, $2) RETURNING account_id::text`, loan, uuid.NewString()+uuid.NewString()[:28])
	insert("loan_charges", `INSERT INTO loan_charges (transaction_id, account_id) VALUES ($1, $2) RETURNING transaction_id::text`, tx, loan)
	insert("category_rules", `INSERT INTO category_rules (account_id, pattern) VALUES ($1, 'food') RETURNING id::text`, expense)
	insert("paikot_links", `INSERT INTO paikot_links (account_id, card_id) VALUES ($1, $2) RETURNING account_id::text`, bank, card)
	sched := insert("scheduled_transactions", `INSERT INTO scheduled_transactions (user_id, name, schedule_type, transaction_type, start_date, frequency)
		VALUES ($1, 'Plan', 'INSTALLMENT', 'EXPENSE', '2026-01-01', 'ONCE') RETURNING id::text`, s.User)
	insert("scheduled_transaction_occurrences", `INSERT INTO scheduled_transaction_occurrences (scheduled_transaction_id, scheduled_date)
		VALUES ($1, '2026-02-01') RETURNING id::text`, sched)
	return s
}
