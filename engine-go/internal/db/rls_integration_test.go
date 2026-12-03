package db_test

import (
	"context"
	"errors"
	"testing"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/kaloy/finankal/engine-go/internal/db"
	"github.com/kaloy/finankal/engine-go/internal/testdb"
)

// These run against the throwaway TEST_DATABASE_URL database. Seeding and the schema checks use the superuser pool;
// everything that must be filtered by row-level security goes through the app pool.

func count(t *testing.T, ctx context.Context, pool *pgxpool.Pool, table string) int {
	t.Helper()
	var n int
	if err := pool.QueryRow(ctx, "SELECT count(*) FROM "+table).Scan(&n); err != nil {
		t.Fatalf("%s: %v", table, err)
	}
	return n
}

func TestNoUserSeesNoRows(t *testing.T) {
	owner, app := testdb.Pools(t)
	seeded := testdb.Seed(t, owner)
	for table := range seeded.IDs {
		if n := count(t, context.Background(), app, table); n != 0 {
			t.Errorf("%s: %d rows visible with no user", table, n)
		}
	}
}

func TestOwnUserSeesOwnRows(t *testing.T) {
	owner, app := testdb.Pools(t)
	seeded := testdb.Seed(t, owner)
	ctx := db.WithUser(context.Background(), seeded.User)
	for table := range seeded.IDs {
		if n := count(t, ctx, app, table); n == 0 {
			t.Errorf("%s: owner sees no rows", table)
		}
	}
}

func TestOtherUserCannotTouch(t *testing.T) {
	owner, app := testdb.Pools(t)
	seeded := testdb.Seed(t, owner)
	ctx := db.WithUser(context.Background(), uuid.New())
	for table := range seeded.IDs {
		if n := count(t, ctx, app, table); n != 0 {
			t.Errorf("%s: %d rows visible to another user", table, n)
		}
	}

	account := seeded.IDs["accounts"]
	tag, err := app.Exec(ctx, `UPDATE accounts SET name = 'x' WHERE id = $1`, account)
	if err != nil || tag.RowsAffected() != 0 {
		t.Errorf("update: rows=%d err=%v", tag.RowsAffected(), err)
	}
	tag, err = app.Exec(ctx, `DELETE FROM accounts WHERE id = $1`, account)
	if err != nil || tag.RowsAffected() != 0 {
		t.Errorf("delete: rows=%d err=%v", tag.RowsAffected(), err)
	}
	_, err = app.Exec(ctx, `INSERT INTO accounts (user_id, name, type) VALUES ($1, 'x', 'ASSET')`, seeded.User)
	var pgErr *pgconn.PgError
	if !errors.As(err, &pgErr) || pgErr.Code != "42501" {
		t.Errorf("insert for another user: want 42501, got %v", err)
	}
}

func TestConnectionForgetsUser(t *testing.T) {
	owner, _ := testdb.Pools(t)
	seeded := testdb.Seed(t, owner)
	// A single connection, so the second query must reuse the one the first query used.
	_, app := testdb.PoolsMaxConns(t, 1)

	if n := count(t, db.WithUser(context.Background(), seeded.User), app, "accounts"); n == 0 {
		t.Fatal("owner sees no accounts")
	}
	var got string
	if err := app.QueryRow(context.Background(), `SELECT current_setting('app.user_id', true)`).Scan(&got); err != nil {
		t.Fatal(err)
	}
	if got != "" {
		t.Errorf("app.user_id = %q on the next request, want empty", got)
	}
	if n := count(t, context.Background(), app, "accounts"); n != 0 {
		t.Errorf("next request without a user sees %d accounts", n)
	}
}

func TestEveryTableHasForcedRLS(t *testing.T) {
	owner, _ := testdb.Pools(t)
	rows, err := owner.Query(context.Background(), `
		SELECT c.relname FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
		WHERE n.nspname = 'public' AND c.relkind = 'r' AND (NOT c.relrowsecurity OR NOT c.relforcerowsecurity)`)
	if err != nil {
		t.Fatal(err)
	}
	defer rows.Close()
	for rows.Next() {
		var name string
		if err := rows.Scan(&name); err != nil {
			t.Fatal(err)
		}
		t.Errorf("%s has no forced row-level security", name)
	}
	if err := rows.Err(); err != nil {
		t.Fatal(err)
	}
}

func TestBypassRoleRefused(t *testing.T) {
	owner, app := testdb.Pools(t)
	if err := db.CheckNoRLSBypass(context.Background(), owner); err == nil {
		t.Error("the superuser pool was accepted")
	}
	if err := db.CheckNoRLSBypass(context.Background(), app); err != nil {
		t.Errorf("the app role was refused: %v", err)
	}
}
