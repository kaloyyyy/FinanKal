package main

import (
	"context"
	"testing"

	"github.com/google/uuid"
	"github.com/kaloy/finankal/engine-go/finance"
	"github.com/kaloy/finankal/engine-go/internal/db"
	"google.golang.org/grpc"
)

func TestUserInterceptor(t *testing.T) {
	id := uuid.New()
	cases := []struct {
		name string
		req  any
		want bool
	}{
		{"valid user", &finance.GetBalanceRequest{UserId: id.String()}, true},
		{"empty user", &finance.GetBalanceRequest{}, false},
		{"malformed user", &finance.GetBalanceRequest{UserId: "nope"}, false},
		{"no user_id field", struct{}{}, false},
	}
	for _, c := range cases {
		var got uuid.UUID
		var ok bool
		_, err := userInterceptor(context.Background(), c.req, nil, grpc.UnaryHandler(func(ctx context.Context, _ any) (any, error) {
			got, ok = db.UserFrom(ctx)
			return nil, nil
		}))
		if err != nil || ok != c.want || (ok && got != id) {
			t.Errorf("%s: user=%v ok=%v err=%v", c.name, got, ok, err)
		}
	}
}
