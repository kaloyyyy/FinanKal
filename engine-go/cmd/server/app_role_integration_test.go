package main

import (
	"context"
	"slices"
	"testing"

	"github.com/google/uuid"
	"github.com/kaloy/finankal/engine-go/finance"
	"github.com/kaloy/finankal/engine-go/internal/testdb"
	"github.com/kaloy/finankal/engine-go/internal/users"
	"google.golang.org/protobuf/types/known/timestamppb"
)

// TestAppRoleNormalUse runs the server as finankal_app, the way production does, with each call's user set by
// userInterceptor. The ownership tests run as the superuser, so only this one proves the row-level security
// policies let a user's legitimate reads and writes through.
func TestAppRoleNormalUse(t *testing.T) {
	owner, app := testdb.Pools(t)
	s := serverOn(app, testRedis(t))
	ctx := context.Background()

	// Each user is created through the SECURITY DEFINER function: the app role can't insert into users itself.
	type person struct {
		id  string
		ctx context.Context
	}
	newPerson := func() person {
		id, err := users.NewService(app, nil).Resolve(ctx, "auth0|"+uuid.NewString(), "", "")
		if err != nil {
			t.Fatal(err)
		}
		p := person{id: id.String(), ctx: ctx}
		_, _ = userInterceptor(ctx, &finance.GetUserAccountsRequest{UserId: p.id}, nil, func(c context.Context, _ any) (any, error) {
			p.ctx = c
			return nil, nil
		})
		return p
	}

	// run drives the happy paths and returns the ids of every account it made.
	run := func(p person) []string {
		must := func(err error) {
			t.Helper()
			if err != nil {
				t.Fatal(err)
			}
		}
		var bank, expense, owed, card, statementID, occurrence string

		imp, err := s.ImportBankStatement(p.ctx, &finance.ImportBankStatementRequest{
			UserId: p.id, AccountNumber: uuid.NewString()[:12], AccountName: "Bank", Bank: "Test Bank", PeriodStart: "2026-01-01", PeriodEnd: "2026-01-31",
			FileSha256: sha(), Rows: []*finance.StatementRow{
				{Date: "2026-01-05", Description: "pay", Amount: "1000", Category: "Salary Income"},
				{Date: "2026-01-06", Description: "lunch", Amount: "50", MoneyOut: true, Category: "Food"},
			},
		})
		must(err)
		bank = imp.AccountId
		if _, err := s.ListBankStatements(p.ctx, &finance.ListBankStatementsRequest{UserId: p.id}); err != nil {
			t.Fatal(err)
		}

		// A plain account insert, as the app role with the user set.
		account := func(name, typ string) string {
			var id string
			must(app.QueryRow(p.ctx, `INSERT INTO accounts (user_id, name, type) VALUES ($1, $2, $3) RETURNING id::text`, p.id, name, typ).Scan(&id))
			return id
		}
		expense, owed = account("Snacks", "EXPENSE"), account("Owed", "LIABILITY")

		tx, err := s.CreateTransaction(p.ctx, &finance.CreateTransactionRequest{UserId: p.id, Description: "snack", Entries: []*finance.Entry{
			{AccountId: bank, Amount: "20", Type: "CREDIT"}, {AccountId: expense, Amount: "20", Type: "DEBIT"},
		}})
		must(err)
		loaded, err := s.GetTransaction(p.ctx, &finance.GetTransactionRequest{UserId: p.id, TransactionId: tx.TransactionId})
		must(err)
		var edited []*finance.TransactionEntry
		for _, e := range loaded.Entries {
			edited = append(edited, &finance.TransactionEntry{Id: e.Id, AccountId: e.AccountId, Amount: "25", Type: e.Type})
		}
		_, err = s.UpdateTransaction(p.ctx, &finance.UpdateTransactionRequest{UserId: p.id, TransactionId: tx.TransactionId, Description: "snacks", Entries: edited})
		must(err)
		_, err = s.DeleteTransaction(p.ctx, &finance.DeleteTransactionRequest{UserId: p.id, TransactionId: tx.TransactionId})
		must(err)

		c, err := s.CreateCreditCard(p.ctx, &finance.CreateCreditCardRequest{UserId: p.id, AccountName: "Card", CreditLimit: "1000", BillingDay: 15, PaymentDueDays: 20})
		must(err)
		card = c.CreditCardId
		_, err = s.RecordCreditCardTransaction(p.ctx, &finance.RecordCreditCardTransactionRequest{UserId: p.id, CardId: card, Amount: "100", Description: "shoes", PurchaseDate: timestamppb.Now()})
		must(err)
		must(app.QueryRow(p.ctx, `SELECT id::text FROM credit_card_statements WHERE credit_card_id = $1`, card).Scan(&statementID))
		_, err = s.PayCreditCardStatement(p.ctx, &finance.PayCreditCardStatementRequest{UserId: p.id, CardId: card, StatementId: statementID, PaymentAccountId: bank, Amount: "40"})
		must(err)
		_, err = s.GetCreditCardStatement(p.ctx, &finance.GetCreditCardStatementRequest{UserId: p.id, StatementId: statementID})
		must(err)

		plan := func(name string) string {
			r, err := s.CreateInstallments(p.ctx, &finance.CreateInstallmentsRequest{
				UserId: p.id, Name: name, SourceAccountId: bank, AccountId: owed,
				Installments: []*finance.Installment{{DueDate: "2026-02-01", Amount: "10"}, {DueDate: "2026-03-01", Amount: "10"}},
			})
			must(err)
			return r.ScheduleId
		}
		paid := plan("Plan")
		must(app.QueryRow(p.ctx, `SELECT id::text FROM scheduled_transaction_occurrences WHERE scheduled_transaction_id = $1 ORDER BY scheduled_date LIMIT 1`, paid).Scan(&occurrence))
		_, err = s.PayInstallment(p.ctx, &finance.PayInstallmentRequest{UserId: p.id, OccurrenceId: occurrence})
		must(err)
		_, err = s.DeleteInstallments(p.ctx, &finance.DeleteInstallmentsRequest{UserId: p.id, ScheduleId: plan("Gone")})
		must(err)

		l, err := s.ImportLoan(p.ctx, &finance.ImportLoanRequest{
			UserId: p.id, AccountNumber: uuid.NewString()[:20], AccountName: "Loan", BookedOn: "2026-01-01", Amount: "1000", Deducted: "10",
			DailyRate: "0.001", ScheduleName: "Loan plan", FileSha256: sha(), SourceAccountId: bank,
			Installments: []*finance.Installment{{DueDate: "2026-02-01", Amount: "500"}, {DueDate: "2026-03-01", Amount: "500"}},
		})
		must(err)
		_, err = s.SetPaikotLink(p.ctx, &finance.SetPaikotLinkRequest{UserId: p.id, AccountId: l.AccountId, CardId: card, FeePercent: "1"})
		must(err)
		_, err = s.GetMoneyFlows(p.ctx, &finance.GetMoneyFlowsRequest{UserId: p.id, From: "2026-01-01", To: "2026-12-31"})
		must(err)
		_, err = s.GetPayables(p.ctx, &finance.GetPayablesRequest{UserId: p.id})
		must(err)

		list, err := s.GetUserAccounts(p.ctx, &finance.GetUserAccountsRequest{UserId: p.id})
		must(err)
		var got []string
		for _, a := range list.Accounts {
			got = append(got, a.Id)
		}
		for name, want := range map[string]string{"bank": bank, "expense": expense, "liability": owed, "card": card, "loan": l.AccountId} {
			if !slices.Contains(got, want) {
				t.Errorf("%s account %s missing from the user's own list", name, want)
			}
		}
		return got
	}

	a, b := newPerson(), newPerson()
	gotA, gotB := run(a), run(b)

	// Everything returned is the user's own: the lists match what the database holds per user, and don't overlap.
	for _, c := range []struct {
		p   person
		got []string
	}{{a, gotA}, {b, gotB}} {
		var owned []string
		rows, err := owner.Query(ctx, `SELECT id::text FROM accounts WHERE user_id = $1`, c.p.id)
		if err != nil {
			t.Fatal(err)
		}
		for rows.Next() {
			var id string
			if err := rows.Scan(&id); err != nil {
				t.Fatal(err)
			}
			owned = append(owned, id)
		}
		rows.Close()
		slices.Sort(owned)
		slices.Sort(c.got)
		if !slices.Equal(owned, c.got) {
			t.Errorf("user %s sees accounts %v, owns %v", c.p.id, c.got, owned)
		}
	}
}
