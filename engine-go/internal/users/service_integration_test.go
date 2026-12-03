package users_test

import (
	"context"
	"encoding/json"
	"os"
	"strconv"
	"strings"
	"sync"
	"testing"

	"errors"
	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/kaloy/finankal/engine-go/internal/cache"
	"github.com/kaloy/finankal/engine-go/internal/db"
	"github.com/kaloy/finankal/engine-go/internal/testdb"
	"github.com/kaloy/finankal/engine-go/internal/users"
	"github.com/redis/go-redis/v9"
)

// These run against the throwaway TEST_DATABASE_URL database; the service runs on the app pool like in production.

func TestResolveParallelGivesOneUser(t *testing.T) {
	owner, app := testdb.Pools(t)
	svc := users.NewService(app, nil)
	subject := "auth0|" + uuid.NewString()

	ids := make([]uuid.UUID, 10)
	errs := make([]error, 10)
	var wg sync.WaitGroup
	for i := range ids {
		wg.Add(1)
		go func() {
			defer wg.Done()
			ids[i], errs[i] = svc.Resolve(context.Background(), subject, "x@e.com", "")
		}()
	}
	wg.Wait()
	for i := range ids {
		if errs[i] != nil || ids[i] != ids[0] {
			t.Fatalf("call %d: %v %v, want %v", i, ids[i], errs[i], ids[0])
		}
	}

	var n int
	var name string
	if err := owner.QueryRow(context.Background(), `SELECT count(*), min(name) FROM users WHERE auth_subject = $1`, subject).Scan(&n, &name); err != nil {
		t.Fatal(err)
	}
	if n != 1 || name != "x@e.com" {
		t.Errorf("users = %d, name = %q; want 1 row named x@e.com", n, name)
	}
}

func TestResolveRefusesDisabled(t *testing.T) {
	owner, app := testdb.Pools(t)
	svc := users.NewService(app, nil)
	ctx := context.Background()
	subject := "auth0|" + uuid.NewString()

	id, err := svc.Resolve(ctx, subject, "", "")
	if err != nil {
		t.Fatal(err)
	}
	if _, err := owner.Exec(ctx, `UPDATE users SET disabled_at = now() WHERE id = $1`, id); err != nil {
		t.Fatal(err)
	}
	if _, err := svc.Resolve(ctx, subject, "", ""); !errors.Is(err, users.ErrDisabled) {
		t.Errorf("disabled user: %v, want ErrDisabled", err)
	}
	if _, err := svc.Resolve(ctx, "", "", ""); !errors.Is(err, users.ErrInvalidUser) {
		t.Errorf("empty subject: %v, want ErrInvalidUser", err)
	}
}

func TestStatementName(t *testing.T) {
	_, app := testdb.Pools(t)
	svc := users.NewService(app, nil)
	ctx := context.Background()
	id, err := svc.Resolve(ctx, "auth0|"+uuid.NewString(), "a@e.com", "A")
	if err != nil {
		t.Fatal(err)
	}
	ctx = db.WithUser(ctx, id)

	set := func(name string) string {
		t.Helper()
		if err := svc.SetStatementName(ctx, id, name); err != nil {
			t.Fatal(err)
		}
		p, err := svc.Profile(ctx, id)
		if err != nil {
			t.Fatal(err)
		}
		return p.StatementName
	}
	if got := set("  Juan Dela  "); got != "Juan Dela" {
		t.Errorf("trimmed name = %q", got)
	}
	if got := set(""); got != "" {
		t.Errorf("cleared name = %q", got)
	}
	if err := svc.SetStatementName(ctx, id, strings.Repeat("x", 256)); !errors.Is(err, users.ErrInvalidUser) {
		t.Errorf("256 characters: %v, want ErrInvalidUser", err)
	}
}

func TestExportHasOnlyOwnRows(t *testing.T) {
	owner, app := testdb.Pools(t)
	svc := users.NewService(app, nil)
	a, b := testdb.Seed(t, owner), testdb.Seed(t, owner)

	out, err := svc.Export(db.WithUser(context.Background(), a.User), a.User)
	if err != nil {
		t.Fatal(err)
	}
	var tables map[string][]json.RawMessage
	if err := json.Unmarshal(out, &tables); err != nil {
		t.Fatal(err)
	}
	for table, id := range a.IDs {
		rows, ok := tables[table]
		if !ok || len(rows) == 0 {
			t.Errorf("%s missing from the export", table)
		}
		if !strings.Contains(string(out), id) {
			t.Errorf("%s: own row %s not exported", table, id)
		}
	}
	for table, id := range b.IDs {
		if strings.Contains(string(out), id) {
			t.Errorf("%s: another user's row %s was exported", table, id)
		}
	}
}

func TestExportRefusesBypassRole(t *testing.T) {
	owner, app := testdb.Pools(t)
	a := testdb.Seed(t, owner)
	// The superuser pool sees every row, so exporting through it would leak other users' data.
	if _, err := users.NewService(owner, nil).Export(db.WithUser(context.Background(), a.User), a.User); err == nil {
		t.Error("export through a role that bypasses RLS should fail")
	}
	// The app role with a different user set must refuse too.
	if _, err := users.NewService(app, nil).Export(db.WithUser(context.Background(), uuid.New()), a.User); err == nil {
		t.Error("export for a user other than the connection's should fail")
	}
}

func TestDeleteRemovesOnlyOwnRows(t *testing.T) {
	owner, app := testdb.Pools(t)
	a, b := testdb.Seed(t, owner), testdb.Seed(t, owner)
	ctx := context.Background()

	// Redis is optional; with it, the user's and their accounts' cache keys must go too.
	var rdb *redis.Client
	var keys []string
	if addr := os.Getenv("TEST_REDIS_ADDR"); addr != "" {
		n, _ := strconv.Atoi(os.Getenv("TEST_REDIS_DB"))
		rdb = redis.NewClient(&redis.Options{Addr: addr, Password: os.Getenv("TEST_REDIS_PASSWORD"), DB: n})
		t.Cleanup(func() { rdb.Close() })
		keys = []string{
			cache.UserNetWorthKey(a.User),
			cache.AccountBalanceKey(uuid.MustParse(a.IDs["accounts"])),
			cache.CreditCardKey(uuid.MustParse(a.IDs["credit_cards"])),
		}
		for _, k := range keys {
			if err := rdb.Set(ctx, k, "x", 0).Err(); err != nil {
				t.Fatal(err)
			}
		}
	}

	if err := users.NewService(app, rdb).Delete(db.WithUser(ctx, a.User), a.User); err != nil {
		t.Fatal(err)
	}
	for _, k := range keys {
		if n, _ := rdb.Exists(ctx, k).Result(); n != 0 {
			t.Errorf("cache key %s survived", k)
		}
	}

	exists := func(table, id string) bool {
		t.Helper()
		var n int
		// Every seeded key is the table's first column or its id, both cast to text.
		col := map[string]string{"credit_card_entries": "statement_id", "loans": "account_id", "loan_charges": "transaction_id", "paikot_links": "account_id"}[table]
		if col == "" {
			col = "id"
		}
		if err := owner.QueryRow(ctx, "SELECT count(*) FROM "+table+" WHERE "+col+"::text = $1", id).Scan(&n); err != nil {
			t.Fatal(err)
		}
		return n > 0
	}
	for table, id := range a.IDs {
		if exists(table, id) {
			t.Errorf("%s: deleted user's row remains", table)
		}
	}
	for table, id := range b.IDs {
		if !exists(table, id) {
			t.Errorf("%s: other user's row is gone", table)
		}
	}

	// A user who no longer exists is not found.
	if err := users.NewService(app, rdb).Delete(db.WithUser(ctx, a.User), a.User); !errors.Is(err, pgx.ErrNoRows) {
		t.Errorf("second delete: %v, want ErrNoRows", err)
	}
}
