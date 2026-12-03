package credit

import (
	"context"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
)

// GetStatement is deliberately uncached: it is read before paying, so it must not be stale.
func (s *Service) GetStatement(ctx context.Context, userID, statementID uuid.UUID) (*CreditCardStatement, error) {
	statement, err := s.statementRepo.GetStatement(ctx, statementID)
	if err != nil {
		return nil, err
	}
	if err := s.ownCard(ctx, userID, statement.CardID); err != nil {
		return nil, err
	}
	return statement, nil
}

// ownCard returns pgx.ErrNoRows (not found) when the card account is missing or isn't the user's.
func (s *Service) ownCard(ctx context.Context, userID, cardID uuid.UUID) error {
	owner, err := s.ledgerRepo.GetUserIDFromAccount(ctx, cardID)
	if err != nil {
		return err
	}
	if owner != userID {
		return pgx.ErrNoRows
	}
	return nil
}
