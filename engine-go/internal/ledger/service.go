package ledger

import (
	"context"
	"fmt"
	"time"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/kaloy/finankal/engine-go/internal/cache"
	"github.com/redis/go-redis/v9"
	"github.com/shopspring/decimal"
)

type Service struct {
	repo  *LedgerRepository
	redis *redis.Client
}

func NewService(repo *LedgerRepository, redis *redis.Client) *Service {
	return &Service{repo: repo, redis: redis}
}

func (s *Service) CreateTransaction(
	ctx context.Context,
	userID uuid.UUID,
	description string,
	entries []Entry,
	occurredAt *time.Time, // nil = now
) (uuid.UUID, error) {

	if err := validateEntries(entries); err != nil {
		return uuid.Nil, err
	}

	// An entry on another user's account would change their balance, so it counts as a missing account.
	for _, entry := range entries {
		if err := s.ownAccount(ctx, userID, entry.AccountID); err != nil {
			return uuid.Nil, err
		}
	}

	tx, err := s.repo.BeginTx(ctx)
	if err != nil {
		return uuid.Nil, err
	}

	// If Commit succeeds, Rollback does nothing.
	defer tx.Rollback(ctx)

	transactionID, err := s.repo.CreateTransactionTx(ctx, tx, userID, description, occurredAt)
	if err != nil {
		return uuid.Nil, err
	}

	accountIDs := make([]uuid.UUID, 0, len(entries))

	for _, entry := range entries {
		if _, err := s.repo.InsertEntryTx(ctx, tx, transactionID, entry.AccountID, entry.Amount, entry.Type); err != nil {
			return uuid.Nil, err
		}

		accountIDs = append(accountIDs, entry.AccountID)
	}

	if err := tx.Commit(ctx); err != nil {
		return uuid.Nil, err
	}

	// Invalidate caches only AFTER successful commit.
	cache.InvalidateTransaction(ctx, s.redis, userID, accountIDs...)

	return transactionID, nil
}

// ClearTransactions deletes all of the user's transactions and keeps their accounts.
func (s *Service) ClearTransactions(ctx context.Context, userID uuid.UUID) (int64, error) {
	accounts, err := s.repo.GetUserAccounts(ctx, userID)
	if err != nil {
		return 0, err
	}

	tx, err := s.repo.BeginTx(ctx)
	if err != nil {
		return 0, err
	}
	defer tx.Rollback(ctx)

	deleted, err := s.repo.DeleteUserTransactionsTx(ctx, tx, userID)
	if err != nil {
		return 0, err
	}
	if err := tx.Commit(ctx); err != nil {
		return 0, err
	}

	// Every balance, summary and ledger of the user's accounts is now stale.
	accountIDs := make([]uuid.UUID, 0, len(accounts))
	for _, account := range accounts {
		if account.Type == string(CREDIT_CARD) {
			cache.InvalidateCreditCard(ctx, s.redis, account.ID, userID)
		}
		accountIDs = append(accountIDs, account.ID)
	}
	cache.InvalidateTransaction(ctx, s.redis, userID, accountIDs...)

	return deleted, nil
}

// UpdateTransaction changes one of the user's transactions: its description, date (nil keeps it) and each
// entry's account, amount and type. Every current entry must be given, by id; none can be removed. An entry
// without an id is a fee being added (see checkEdit); one without an account goes to TransferFeeAccount.
func (s *Service) UpdateTransaction(
	ctx context.Context,
	userID uuid.UUID,
	transactionID uuid.UUID,
	description string,
	occurredAt *time.Time,
	entries []Entry,
) error {
	if err := validateEntries(entries); err != nil {
		return err
	}
	current, err := s.ownTransaction(ctx, userID, transactionID)
	if err != nil {
		return err
	}
	if err := checkEdit(current.Entries, entries); err != nil {
		return err
	}

	touched := make([]uuid.UUID, 0, 2*len(entries))
	for _, e := range current.Entries {
		touched = append(touched, e.AccountID)
	}
	for _, e := range entries {
		if e.ID == uuid.Nil && e.AccountID == uuid.Nil {
			continue // the Transfer Fees account, found or created below
		}
		if err := s.ownAccount(ctx, userID, e.AccountID); err != nil {
			return err
		}
		if e.ID == uuid.Nil {
			_, accountType, _, err := s.repo.GetAccount(ctx, e.AccountID)
			if err != nil {
				return err
			}
			if accountType != EXPENSE {
				return fmt.Errorf("%w: a fee must go to an expense account", ErrInvalidTransaction)
			}
		}
		touched = append(touched, e.AccountID)
	}

	tx, err := s.repo.BeginTx(ctx)
	if err != nil {
		return err
	}
	defer tx.Rollback(ctx)
	for i, e := range entries {
		if e.ID == uuid.Nil && e.AccountID == uuid.Nil {
			feeID, err := s.repo.EnsureAccountTx(ctx, tx, userID, EXPENSE, TransferFeeAccount)
			if err != nil {
				return err
			}
			entries[i].AccountID = feeID
			touched = append(touched, feeID)
		}
	}
	if err := s.repo.UpdateTransactionTx(ctx, tx, transactionID, description, occurredAt, entries); err != nil {
		return err
	}
	if err := tx.Commit(ctx); err != nil {
		return err
	}

	s.invalidate(ctx, userID, touched)
	return nil
}

// DeleteTransaction deletes one of the user's transactions.
func (s *Service) DeleteTransaction(ctx context.Context, userID, transactionID uuid.UUID) error {
	current, err := s.ownTransaction(ctx, userID, transactionID)
	if err != nil {
		return err
	}

	tx, err := s.repo.BeginTx(ctx)
	if err != nil {
		return err
	}
	defer tx.Rollback(ctx)
	if err := s.repo.DeleteTransactionTx(ctx, tx, transactionID); err != nil {
		return err
	}
	if err := tx.Commit(ctx); err != nil {
		return err
	}

	touched := make([]uuid.UUID, 0, len(current.Entries))
	for _, e := range current.Entries {
		touched = append(touched, e.AccountID)
	}
	s.invalidate(ctx, userID, touched)
	return nil
}

// ownTransaction loads a transaction, or pgx.ErrNoRows (not found) when it isn't one of the user's.
func (s *Service) ownTransaction(ctx context.Context, userID, transactionID uuid.UUID) (*TransactionDetail, error) {
	t, err := s.repo.GetTransaction(ctx, transactionID)
	if err != nil {
		return nil, err
	}
	// Every entry is on one user's accounts (CreateTransaction checks), so the first one tells whose it is.
	if len(t.Entries) == 0 {
		return nil, pgx.ErrNoRows
	}
	owner, err := s.repo.GetUserIDFromAccount(ctx, t.Entries[0].AccountID)
	if err != nil {
		return nil, err
	}
	if owner != userID {
		return nil, pgx.ErrNoRows
	}
	return t, nil
}

// ownAccount returns pgx.ErrNoRows (not found) when the account is missing or isn't the user's.
func (s *Service) ownAccount(ctx context.Context, userID, accountID uuid.UUID) error {
	owner, err := s.repo.GetUserIDFromAccount(ctx, accountID)
	if err != nil {
		return err
	}
	if owner != userID {
		return pgx.ErrNoRows
	}
	return nil
}

// invalidate drops the cached balances, ledgers and summaries of the accounts a change touched.
func (s *Service) invalidate(ctx context.Context, userID uuid.UUID, accountIDs []uuid.UUID) {
	for _, id := range accountIDs {
		if _, accountType, _, err := s.repo.GetAccount(ctx, id); err == nil && accountType == CREDIT_CARD {
			cache.InvalidateCreditCard(ctx, s.redis, id, userID)
		}
	}
	cache.InvalidateTransaction(ctx, s.redis, userID, accountIDs...)
}

func (s *Service) GetUserAccounts(ctx context.Context, userID uuid.UUID) ([]Account, error) {
	return cache.GetOrLoad(ctx, s.redis, cache.UserAccountsKey(userID), 5*time.Minute, func() ([]Account, error) {
		return s.repo.GetUserAccounts(ctx, userID)
	})
}

func (s *Service) GetBalance(ctx context.Context, userID, accountID uuid.UUID) (decimal.Decimal, error) {
	if err := s.ownAccount(ctx, userID, accountID); err != nil {
		return decimal.Zero, err
	}
	return cache.GetOrLoad(ctx, s.redis, cache.AccountBalanceKey(accountID), 5*time.Minute, func() (decimal.Decimal, error) {
		return s.repo.GetBalance(ctx, accountID)
	})
}

func (s *Service) GetAccountSummary(ctx context.Context, userID, accountID uuid.UUID) (*AccountSummary, error) {
	if err := s.ownAccount(ctx, userID, accountID); err != nil {
		return nil, err
	}
	return cache.GetOrLoad(ctx, s.redis, cache.AccountSummaryKey(accountID), 10*time.Minute, func() (*AccountSummary, error) {
		name, accountType, createdAt, err := s.repo.GetAccount(ctx, accountID)
		if err != nil {
			return nil, err
		}

		balance, err := s.repo.GetBalance(ctx, accountID)
		if err != nil {
			return nil, err
		}

		return &AccountSummary{
			AccountID: accountID,
			Name:      name,
			Type:      accountType,
			Balance:   balance,
			CreatedAt: createdAt,
		}, nil
	})
}

func (s *Service) GetLedgerEntries(ctx context.Context, userID, accountID uuid.UUID) ([]Entry, error) {
	if err := s.ownAccount(ctx, userID, accountID); err != nil {
		return nil, err
	}
	return cache.GetOrLoad(ctx, s.redis, cache.AccountLedgerEntriesKey(accountID), 2*time.Minute, func() ([]Entry, error) {
		return s.repo.GetLedgerEntries(ctx, accountID)
	})
}

func (s *Service) GetUserTotalCredit(ctx context.Context, userID uuid.UUID) (decimal.Decimal, error) {
	return cache.GetOrLoad(ctx, s.redis, cache.UserTotalCreditKey(userID), 5*time.Minute, func() (decimal.Decimal, error) {
		return s.repo.GetUserTotalCredit(ctx, userID)
	})
}

func (s *Service) GetUserTotalDebit(ctx context.Context, userID uuid.UUID) (decimal.Decimal, error) {
	return cache.GetOrLoad(ctx, s.redis, cache.UserTotalDebitKey(userID), 5*time.Minute, func() (decimal.Decimal, error) {
		return s.repo.GetUserTotalDebit(ctx, userID)
	})
}

func (s *Service) GetUserNetWorth(ctx context.Context, userID uuid.UUID) (decimal.Decimal, error) {
	return cache.GetOrLoad(ctx, s.redis, cache.UserNetWorthKey(userID), 5*time.Minute, func() (decimal.Decimal, error) {
		return s.repo.GetUserNetWorth(ctx, userID)
	})
}

func (s *Service) GetUserRecentTransactions(ctx context.Context, userID uuid.UUID, limit int) ([]RecentTransaction, error) {
	return s.repo.GetUserRecentTransactions(ctx, userID, limit)
}

func (s *Service) GetMoneyFlows(ctx context.Context, userID uuid.UUID, from, to *time.Time) ([]MoneyFlow, error) {
	return s.repo.GetMoneyFlows(ctx, userID, from, to)
}

func (s *Service) GetTransaction(ctx context.Context, userID, transactionID uuid.UUID) (*TransactionDetail, error) {
	return s.ownTransaction(ctx, userID, transactionID)
}

func (s *Service) GetUserTransactions(ctx context.Context, userID uuid.UUID, limit int, offset int) ([]TransactionDetail, int, error) {
	return s.repo.GetUserTransactions(ctx, userID, limit, offset)
}
