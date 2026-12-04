package main

import (
	"context"
	"log"
	"net"
	"os"
	"path/filepath"

	"github.com/google/uuid"
	"github.com/joho/godotenv"
	"github.com/kaloy/finankal/engine-go/finance"
	"github.com/kaloy/finankal/engine-go/internal/cache"
	"github.com/kaloy/finankal/engine-go/internal/credit"
	"github.com/kaloy/finankal/engine-go/internal/db"
	"github.com/kaloy/finankal/engine-go/internal/ledger"
	"github.com/kaloy/finankal/engine-go/internal/loan"
	"github.com/kaloy/finankal/engine-go/internal/schedule"
	"github.com/kaloy/finankal/engine-go/internal/statement"
	"github.com/kaloy/finankal/engine-go/internal/users"
	"google.golang.org/grpc"
	"google.golang.org/grpc/reflection"
)

func main() {
	loadEnvFromRepoRoot()

	// =====================
	// Infrastructure
	// =====================

	dbConn, err := db.NewDB()
	if err != nil {
		log.Fatal(err)
	}

	defer dbConn.Close()

	if err := db.CheckNoRLSBypass(context.Background(), dbConn); err != nil {
		log.Fatal(err)
	}

	log.Println("✓ Connected to PostgreSQL")

	redisClient := cache.NewRedis()

	if err := redisClient.Ping(context.Background()).Err(); err != nil {
		log.Fatalf("Redis connection failed: %v", err)
	}

	log.Println("✓ Connected to Redis")

	// =====================
	// Ledger
	// =====================

	ledgerRepo := ledger.NewLedgerRepository(dbConn)

	ledgerService := ledger.NewService(
		ledgerRepo,
		redisClient,
	)

	// =====================
	// Credit Card
	// =====================

	cardRepo := credit.NewCardRepository(dbConn)
	statementRepo := credit.NewStatementRepository(dbConn)
	entryRepo := credit.NewEntryRepository(dbConn)

	creditService := credit.NewService(
		cardRepo,
		ledgerRepo,
		statementRepo,
		entryRepo,
		redisClient,
	)

	// =====================
	// Scheduling
	// =====================

	scheduleRepo := schedule.NewScheduleRepository(dbConn)

	scheduleService := schedule.NewService(
		scheduleRepo,
		ledgerRepo,
		redisClient,
	)

	// =====================
	// gRPC
	// =====================

	server := NewServer(
		ledgerService,
		creditService,
		scheduleService,
		statement.NewService(ledgerRepo, redisClient),
		loan.NewService(dbConn, redisClient),
		users.NewService(dbConn, redisClient),
	)

	lis, err := net.Listen("tcp", ":50051")
	if err != nil {
		log.Fatal(err)
	}

	grpcServer := grpc.NewServer(grpc.UnaryInterceptor(userInterceptor))

	finance.RegisterFinanceEngineServer(
		grpcServer,
		server,
	)

	// off by default: the engine trusts user_id, so do not advertise its API
	if os.Getenv("ENGINE_GRPC_REFLECTION") == "true" {
		reflection.Register(grpcServer)
	}

	log.Println("✓ Finance Engine running :50051")

	if err := grpcServer.Serve(lis); err != nil {
		log.Fatal(err)
	}
}

// userInterceptor tells the database who a call is for: the request's own user_id, so there is nothing to disagree with.
// A call without a valid one (HealthCheck, ResolveUser) runs with no user and sees no rows.
func userInterceptor(ctx context.Context, req any, _ *grpc.UnaryServerInfo, handler grpc.UnaryHandler) (any, error) {
	if r, ok := req.(interface{ GetUserId() string }); ok {
		if id, err := uuid.Parse(r.GetUserId()); err == nil {
			ctx = db.WithUser(ctx, id)
		}
	}
	return handler(ctx, req)
}

func loadEnvFromRepoRoot() {
	// If Docker Compose already provided environment variables,
	// don't bother looking for a .env file.
	if os.Getenv("DATABASE_URL") != "" {
		log.Println("Environment variables already provided. Skipping .env loading.")
		return
	}

	dir, err := os.Getwd()
	if err != nil {
		log.Println("Failed to get working directory:", err)
		return
	}

	for {
		envPath := filepath.Join(dir, ".env")
		if _, err := os.Stat(envPath); err == nil {
			if err := godotenv.Load(envPath); err != nil {
				log.Printf("Failed to load .env from %s: %v", envPath, err)
			} else {
				log.Printf("Loaded .env from %s", envPath)
			}
			return
		}

		parent := filepath.Dir(dir)
		if parent == dir {
			break
		}
		dir = parent
	}

	log.Println("No .env file found. Using existing environment variables.")
}
