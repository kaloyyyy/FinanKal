package db

import (
	"context"
	"errors"
	"fmt"
	"log"
	"os"
	"time"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/jackc/pgx/v5/pgxpool"
)

const connectAttempts = 30

type userKey struct{}

// WithUser marks ctx as acting for userID: connections acquired with it only see that user's rows.
func WithUser(ctx context.Context, userID uuid.UUID) context.Context {
	return context.WithValue(ctx, userKey{}, userID)
}

func UserFrom(ctx context.Context) (uuid.UUID, bool) {
	id, ok := ctx.Value(userKey{}).(uuid.UUID)
	return id, ok
}

// PoolConfig is the pool configuration NewPool uses. Every acquire sets app.user_id from the context (empty when
// there is no user, which row-level security treats as no rows) and every release clears it, so a pooled
// connection never carries one request's user into the next.
func PoolConfig(url string) (*pgxpool.Config, error) {
	cfg, err := pgxpool.ParseConfig(url)
	if err != nil {
		return nil, err
	}
	cfg.PrepareConn = func(ctx context.Context, conn *pgx.Conn) (bool, error) {
		id := ""
		if u, ok := UserFrom(ctx); ok {
			id = u.String()
		}
		// false destroys the connection, so a failure never leaves a stale user behind.
		_, err := conn.Exec(ctx, `SELECT set_config('app.user_id', $1, false)`, id)
		return err == nil, err
	}
	cfg.AfterRelease = func(conn *pgx.Conn) bool {
		ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
		defer cancel()
		_, err := conn.Exec(ctx, `SELECT set_config('app.user_id', '', false)`)
		return err == nil
	}
	return cfg, nil
}

func NewPool(ctx context.Context, url string) (*pgxpool.Pool, error) {
	cfg, err := PoolConfig(url)
	if err != nil {
		return nil, err
	}
	return pgxpool.NewWithConfig(ctx, cfg)
}

// CheckNoRLSBypass fails when the role behind q (a pool or a transaction) would ignore row-level security.
func CheckNoRLSBypass(ctx context.Context, q interface {
	QueryRow(context.Context, string, ...any) pgx.Row
}) error {
	var user string
	var bypass bool
	if err := q.QueryRow(ctx, `SELECT current_user::text, rolsuper OR rolbypassrls FROM pg_roles WHERE rolname = current_user`).Scan(&user, &bypass); err != nil {
		return err
	}
	if bypass {
		return fmt.Errorf("database role %q is a superuser or has BYPASSRLS; connect as finankal_app", user)
	}
	return nil
}

func NewDB() (*pgxpool.Pool, error) {
	ctx := context.Background()

	pool, err := NewPool(ctx, os.Getenv("DATABASE_URL"))
	if err != nil {
		return nil, err
	}

	// pgxpool connects lazily, so without this a bad URL only fails on the first request.
	// Retries because docker compose starts this service before Postgres accepts connections.
	for attempt := 1; ; attempt++ {
		err := pool.Ping(ctx)
		if err == nil {
			return pool, nil
		}
		if attempt == connectAttempts {
			pool.Close()
			return nil, err
		}
		time.Sleep(time.Second)
	}
}

func LogPgError(err error) {
	if err == nil {
		return
	}

	log.Printf("Error Type: %T", err)
	log.Printf("Error: %v", err)

	var prepareErr *pgconn.PrepareError
	if errors.As(err, &prepareErr) {
		log.Printf("PrepareError: %+v", prepareErr)
	}

	var pgErr *pgconn.PgError
	if errors.As(err, &pgErr) {
		log.Printf("SQLSTATE: %s", pgErr.Code)
		log.Printf("Message : %s", pgErr.Message)
		log.Printf("Detail  : %s", pgErr.Detail)
		log.Printf("Hint    : %s", pgErr.Hint)
		log.Printf("Table   : %s", pgErr.TableName)
		log.Printf("Column  : %s", pgErr.ColumnName)
		log.Printf("Constraint: %s", pgErr.ConstraintName)
	}
}
