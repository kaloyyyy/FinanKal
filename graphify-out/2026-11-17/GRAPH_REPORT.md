# Graph Report - FinanKal  (2026-11-17)

## Corpus Check
- 177 files · ~103,155 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: (none) 5, .iml 2, .http 1)

## Summary
- 2372 nodes · 5916 edges · 120 communities (65 shown, 55 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 159 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- testing.T
- context.Context
- gRPC Client Interfaces
- Docker Compose Services
- .GetTransaction
- InvalidateTransaction
- Ledger Entries RPC
- Credit Statement RPC
- bigdecimal
- server.go
- GetBalanceRequest
- Cache Invalidation Keys
- google.golang.org/grpc.UnaryServerInterceptor
- Credit Statement Repository
- Spring DTO Mappers
- PayCreditCardStatementRequest
- UI Dev Dependencies
- Create Credit Card RPC
- TransactionResponse
- Spring Transaction Requests
- Health Check RPC
- Pay Statement RPC
- AccountController.java
- utils/payables.ts
- Get Transaction RPC
- ImportLoanRequest
- CreateTransactionRequest
- User Transactions RPC
- Account Balance RPC
- Create Credit Card DTOs
- GlobalExceptionHandler.java
- github.com/google/uuid.UUID
- CreateCreditCardRequest
- CreateInstallmentsRequest
- .CreateTransaction
- ImportBankStatementRequest
- TypeScript Config
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- Recent Transaction Message
- GetPayablesResponse
- GetAccountSummaryResponse
- accounts.ts
- MetricCard.svelte
- Credit Entry Repository
- UI Transactions API
- Spring Transaction Service
- SvelteKit Build Tooling
- BankStatementSummary
- Dashboard Summary Cards
- Server
- UpdateInstallmentsRequest
- google.golang.org/protobuf/reflect/protoreflect.Message
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- Account DTO Mapping
- Spring App Config
- Bank
- StatementXlsxText.java
- finance_grpc.pb.go
- Spring Boot Entrypoint
- Dashboard Page Loader
- Docker gRPC Config
- LedgerTable.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- UI Static Docs
- Account Type Badge
- UnimplementedFinanceEngineServer
- .ClearUserTransactions
- SvelteKit App Types
- Kaloy SQL Script
- .CreateCreditCard
- PayablesCard.svelte
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- Root Maven Module
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- MainApplication.java
- grpc
- grpc
- finankal-ui SvelteKit Project
- transaction.ts
- prettier.config.js
- app.d.ts
- .CreateInstallments
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- .DeleteInstallments
- .DeleteTransaction
- .GetAccountSummary
- .GetCreditCardStatement
- .GetLedgerEntries
- .GetMoneyFlows
- .GetPayables
- .GetUserNetWorth
- .GetUserTotalCredit
- time.Time
- .GetUserTransactions
- .ImportBankStatement
- AccountDto
- main
- StatementRepository
- .ImportLoan
- .ListBankStatements
- .PayInstallment
- .SetPaikotLink
- .UpdateTransaction
- @tailwindcss/typography@^0.5.20
- StatementXlsxTextTest.java

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 72 edges
2. `Server` - 40 edges
3. `UnimplementedFinanceEngineServer` - 36 edges
4. `toStatus()` - 35 edges
5. `FinanceEngineServer` - 35 edges
6. `FinanceEngineClient` - 34 edges
7. `financeEngineClient` - 34 edges
8. `parseID()` - 33 edges
9. `ImportBankStatementRequest` - 32 edges
10. `LedgerRepository` - 32 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `main()` --calls--> `NewServer()`  [INFERRED]
  engine-go/cmd/server/main.go → engine-go/cmd/server/server.go
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestStatementDateMovesOffWeekends()` --calls--> `StatementDateIn()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestNextStatementDateIsThisMonthOrNext()` --calls--> `NextStatementDate()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (120 total, 55 thin omitted)

### Community 0 - "testing.T"
Cohesion: 0.09
Nodes (61): fixture, TestRecordCreditCardTransactionRequiresPurchaseDate(), date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext() (+53 more)

### Community 1 - "context.Context"
Cohesion: 0.10
Nodes (7): GetOrLoad(), TransactionDetail, LedgerRepository, Service, NewService(), validateEntries(), EntryType

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.10
Nodes (33): accountNamed(), balanceBefore(), better(), counterpart(), deleteOpeningBalances(), deleteStatement(), existingRows(), insertStatement() (+25 more)

### Community 3 - "Docker Compose Services"
Cohesion: 0.06
Nodes (7): NewFinanceEngineClient(), GetLoanRequest, GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer

### Community 5 - "InvalidateTransaction"
Cohesion: 0.10
Nodes (18): UpsertBillTx(), book(), booked(), dayStart(), ensureAccount(), entries(), loanPayments(), validate() (+10 more)

### Community 6 - "Ledger Entries RPC"
Cohesion: 0.05
Nodes (40): build, container_name, depends_on, environment, ports, restart, context, dockerfile (+32 more)

### Community 7 - "Credit Statement RPC"
Cohesion: 0.05
Nodes (30): {
        canSubmit,
        loading = false,
        onCancel
    }, Props, Account, {
        accounts,
        entries = $bindable()
    }, creditCount, debitCount, Entry, Props (+22 more)

### Community 8 - "bigdecimal"
Cohesion: 0.09
Nodes (4): RecentTransactionDto, TransactionDto, TransactionPageDto, AccountMapper

### Community 9 - "server.go"
Cohesion: 0.15
Nodes (14): getEnv(), getEnvInt(), NewRedis(), entry(), TestValidateEntries(), last4(), datesInWindow(), generateDates() (+6 more)

### Community 11 - "Cache Invalidation Keys"
Cohesion: 0.11
Nodes (15): lucide-svelte@^1.0.1, area, coords, line, Point, { points = [] }, {
        transactions = []
    }, Props (+7 more)

### Community 12 - "google.golang.org/grpc.UnaryServerInterceptor"
Cohesion: 0.17
Nodes (6): _FinanceEngine_GetBalance_Handler(), _FinanceEngine_GetLoan_Handler(), _FinanceEngine_GetUserAccounts_Handler(), _FinanceEngine_PayCreditCardStatement_Handler(), _FinanceEngine_RecordCreditCardTransaction_Handler(), _FinanceEngine_UpdateInstallments_Handler()

### Community 13 - "Credit Statement Repository"
Cohesion: 0.07
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (4): TransactionController, CreateTransactionRequestDto, TransactionMapper, TransactionService

### Community 16 - "UI Dev Dependencies"
Cohesion: 0.13
Nodes (10): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed (+2 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (9): UserController, CreateInstallmentsRequestDto, Installment, LoanDetailsDto, MoneyFlowDto, Link, Paikot, PayableDto (+1 more)

### Community 18 - "TransactionResponse"
Cohesion: 0.06
Nodes (4): GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.11
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "Health Check RPC"
Cohesion: 0.07
Nodes (3): GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 22 - "AccountController.java"
Cohesion: 0.13
Nodes (6): AccountController, LedgerEntryController, LedgerEntryDto, AccountService, CreditCardService, LedgerEntryService

### Community 23 - "utils/payables.ts"
Cohesion: 0.14
Nodes (20): active, cardStep(), go(), onScroll(), { slides }, meter, {
        tile,
        slices = {}
    }, getMoneyFlows() (+12 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 26 - "CreateTransactionRequest"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, CreateTransactionResponse, RecordCreditCardTransactionRequest, RecordCreditCardTransactionResponse

### Community 28 - "Account Balance RPC"
Cohesion: 0.06
Nodes (3): GetCreditCardStatementRequest, GetCreditCardStatementResponse, AccountType

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.11
Nodes (25): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, svelte-chartjs@^4.0.1 (+17 more)

### Community 31 - "github.com/google/uuid.UUID"
Cohesion: 0.11
Nodes (16): CreditCardPaymentRequest, accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey(), UserCreditCardsKey() (+8 more)

### Community 33 - "CreateInstallmentsRequest"
Cohesion: 0.07
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 35 - "ImportBankStatementRequest"
Cohesion: 0.04
Nodes (3): ImportBankStatementRequest, ImportBankStatementResponse, StatementRow

### Community 36 - "TypeScript Config"
Cohesion: 0.09
Nodes (22): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+14 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.06
Nodes (4): GetMoneyFlowsRequest, GetMoneyFlowsResponse, Entry, MoneyFlow

### Community 43 - "accounts.ts"
Cohesion: 0.09
Nodes (42): deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), getUserAccounts(), LoanDetails, updateLoanDetails() (+34 more)

### Community 44 - "MetricCard.svelte"
Cohesion: 0.33
Nodes (4): Props, {
        totalCredit,
        totalDebit,
        netWorth
    }, Props, {
        title,
        value,
        type="positive"
    }

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 48 - "SvelteKit Build Tooling"
Cohesion: 0.07
Nodes (3): GetUserAccountsRequest, GetUserAccountsResponse, Account

### Community 49 - "BankStatementSummary"
Cohesion: 0.07
Nodes (4): file_finance_proto_rawDescGZIP(), ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

### Community 50 - "Dashboard Summary Cards"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 51 - "Server"
Cohesion: 0.13
Nodes (14): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), TestClampLimit(), TestToStatus(), TestToStatusHidesUnexpectedErrors() (+6 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.13
Nodes (11): NewServer(), collectOccurrences(), scanOccurrence(), scanSchedule(), Installment, Service, NewService(), validateInstallments() (+3 more)

### Community 56 - "Account DTO Mapping"
Cohesion: 0.12
Nodes (14): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, HELD, HIDDEN (+6 more)

### Community 57 - "Spring App Config"
Cohesion: 0.05
Nodes (24): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+16 more)

### Community 58 - "Bank"
Cohesion: 0.14
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 60 - "finance_grpc.pb.go"
Cohesion: 0.18
Nodes (3): _FinanceEngine_GetUserTotalDebit_Handler(), _FinanceEngine_UpdateLoan_Handler(), UnsafeFinanceEngineServer

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.23
Nodes (6): Amount, BankStatementParser, CardSummary, Dated, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Docker gRPC Config"
Cohesion: 0.14
Nodes (15): Transaction, accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days (+7 more)

### Community 64 - "LedgerTable.svelte"
Cohesion: 0.13
Nodes (25): byStatement, calendarMonthKey(), {entries, billingDay, statementShift}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+17 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.26
Nodes (5): DateFormat, Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "UI Static Docs"
Cohesion: 0.08
Nodes (3): file_finance_proto_init(), init(), RecentTransaction

### Community 68 - "Account Type Badge"
Cohesion: 0.19
Nodes (11): badge, Icon, MONEY, { name, type }, tint, lines, bankBackground(), bankBadge() (+3 more)

### Community 69 - "UnimplementedFinanceEngineServer"
Cohesion: 0.18
Nodes (5): _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_GetRecentTransactions_Handler(), _FinanceEngine_HealthCheck_Handler(), UnimplementedFinanceEngineServer, RegisterFinanceEngineServer()

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "PayablesCard.svelte"
Cohesion: 0.07
Nodes (29): colors, { type }, { accounts = [] }, icons, visible, { tile, large = false }, cards, cents() (+21 more)

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (3): LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.14
Nodes (13): columnOf(), Flow, FlowAccount, fmt(), GraphEdge, GraphNode, moneyFlowGraph(), toward() (+5 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 78 - "Root Maven Module"
Cohesion: 0.33
Nodes (5): svelte@^5.56.1, account, loading, AccountDto, svelte

### Community 79 - "Go Module"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 84 - "grpc"
Cohesion: 0.50
Nodes (3): host, grpc, client

### Community 85 - "grpc"
Cohesion: 0.50
Nodes (3): host, grpc, client

### Community 86 - "finankal-ui SvelteKit Project"
Cohesion: 0.67
Nodes (3): finankal-ui SvelteKit Project, SvelteKit HTML Shell Template, Allow-All Crawl Policy

### Community 91 - "lombok.Data"
Cohesion: 0.07
Nodes (10): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto (+2 more)

### Community 107 - "time.Time"
Cohesion: 0.13
Nodes (19): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink (+11 more)

### Community 111 - "main"
Cohesion: 0.08
Nodes (21): CardRepository, EntryRepository, loadEnvFromRepoRoot(), main(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), CreditCardKey() (+13 more)

### Community 112 - "StatementRepository"
Cohesion: 0.27
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

## Knowledge Gaps
- **25 isolated node(s):** `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED`, `FAILED`, `MARIBANK` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 861 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `BankStatementSummary` connect `BankStatementSummary` to `UI Static Docs`, `GetMoneyFlowsRequest`, `GetBalanceRequest`, `UI Transactions API`, `CreateTransactionRequest`?**
  _High betweenness centrality (0.019) - this node is a cross-community bridge._
- **What connects `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `testing.T` be split into smaller, more focused modules?**
  _Cohesion score 0.0853625170998632 - nodes in this community are weakly interconnected._
- **Why does `Payable` connect `Pay Statement RPC` to `UI Static Docs`, `GetMoneyFlowsRequest`, `GetPayablesResponse`, `GetBalanceRequest`, `UI Transactions API`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.0965166908563135 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementResponse` connect `ImportBankStatementRequest` to `Docker Compose Services`, `UI Static Docs`, `GetMoneyFlowsRequest`, `GetBalanceRequest`, `.ImportBankStatement`, `UI Transactions API`, `Server`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.0977891156462585 - nodes in this community are weakly interconnected._