# Graph Report - FinanKal  (2026-11-25)

## Corpus Check
- 192 files · ~114,999 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: (none) 5, .iml 2, .http 1)

## Summary
- 2550 nodes · 6230 edges · 134 communities (70 shown, 64 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 329 edges (avg confidence: 0.79)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0630a9fb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- testing.T
- context.Context
- gRPC Client Interfaces
- github.com/google/uuid.UUID
- TransactionResponse
- github.com/shopspring/decimal.Decimal
- Ledger Entries RPC
- Credit Statement RPC
- bigdecimal
- server.go
- GetBalanceRequest
- ForecastCharts.svelte
- finance_grpc.pb.go
- Credit Statement Repository
- Spring DTO Mappers
- PayCreditCardStatementRequest
- UI Dev Dependencies
- Create Credit Card RPC
- GetUserTransactionsRequest
- Spring Transaction Requests
- Health Check RPC
- Pay Statement RPC
- AccountController.java
- main
- Get Transaction RPC
- ImportLoanRequest
- CreateTransactionRequest
- User Transactions RPC
- Account Balance RPC
- Create Credit Card DTOs
- import/+page.svelte
- accounts/[id]/+page.svelte
- CreateCreditCardRequest
- CreateInstallmentsRequest
- Account
- ImportBankStatementRequest
- TypeScript Config
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- Recent Transaction Message
- UpdateCreditCardRequest
- GetAccountSummaryResponse
- accounts.ts
- UserController.java
- Credit Entry Repository
- finance.pb.go
- Spring Transaction Service
- SvelteKit Build Tooling
- BankStatementSummary
- accounts/+page.svelte
- Server
- UpdateInstallmentsRequest
- google.golang.org/protobuf/reflect/protoreflect.Message
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- .listStatements
- transactions/[id]/+page.svelte
- RecordCreditCardTransactionRequest
- StatementXlsxText.java
- ClearUserTransactionsRequest
- Spring Boot Entrypoint
- Dashboard Page Loader
- Bank
- LedgerTable.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- StatementImageText.java
- Account Type Badge
- setup
- SvelteKit App Types
- Kaloy SQL Script
- StatementRow
- PayablesCard.svelte
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- Root Maven Module
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- DeleteLoanRequest
- MainApplication.java
- grpc
- grpc
- finankal-ui SvelteKit Project
- transaction.ts
- prettier.config.js
- app.d.ts
- AccountType
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- interest_test.go
- StatementCsvText
- time.Time
- transactions/+page.svelte
- .parse
- StatementRepository
- routes/+page.server.ts
- ImportBankStatementResponse
- GlobalExceptionHandler.java
- service_test.go
- MetricCard.svelte
- redis.go
- billing_test.go
- Entry
- +layout.svelte
- entry

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 74 edges
2. `Server` - 39 edges
3. `FinanceEngineServer` - 36 edges
4. `UnimplementedFinanceEngineServer` - 36 edges
5. `toStatus()` - 36 edges
6. `FinanceEngineClient` - 35 edges
7. `financeEngineClient` - 35 edges
8. `parseID()` - 34 edges
9. `LedgerRepository` - 32 edges
10. `ImportBankStatementRequest` - 31 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestCalculateDueDateRules()` --calls--> `CalculateDueDate()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestNextStatementDateIsThisMonthOrNext()` --calls--> `CalculateStartDate()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (134 total, 64 thin omitted)

### Community 0 - "testing.T"
Cohesion: 0.10
Nodes (35): TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), date(), money() (+27 more)

### Community 1 - "context.Context"
Cohesion: 0.09
Nodes (7): GetOrLoad(), TransactionDetail, LedgerRepository, Service, NewService(), validateEntries(), EntryType

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.07
Nodes (43): TestLearnedCategoryNeedsAClearMajority(), accountNamed(), alike(), alnum(), balanceBefore(), better(), categoryFor(), categoryRules() (+35 more)

### Community 3 - "github.com/google/uuid.UUID"
Cohesion: 0.10
Nodes (18): CreditCardPaymentRequest, accountKeys(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey() (+10 more)

### Community 5 - "github.com/shopspring/decimal.Decimal"
Cohesion: 0.07
Nodes (25): Paikot, PaikotLink, validateCardTerms(), AccountType, book(), booked(), dayStart(), ensureAccount() (+17 more)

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
Cohesion: 0.06
Nodes (10): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, Paikot, PayableDto, Key (+2 more)

### Community 9 - "server.go"
Cohesion: 0.23
Nodes (5): loadEnvFromRepoRoot(), validateCardRules(), last4(), kindName(), last4()

### Community 11 - "ForecastCharts.svelte"
Cohesion: 0.21
Nodes (6): { history = [], spending = [] }, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth(), SCENARIOS

### Community 12 - "finance_grpc.pb.go"
Cohesion: 0.09
Nodes (34): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+26 more)

### Community 13 - "Credit Statement Repository"
Cohesion: 0.07
Nodes (3): TransactionEntry, UpdateTransactionRequest, UpdateTransactionResponse

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.09
Nodes (7): TransactionController, CreateTransactionRequestDto, RecentTransactionDto, TransactionDto, AccountMapper, TransactionMapper, TransactionService

### Community 16 - "UI Dev Dependencies"
Cohesion: 0.16
Nodes (10): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, Screenshot (+2 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (3): UserController, Link, UserService

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "Health Check RPC"
Cohesion: 0.07
Nodes (4): file_finance_proto_rawDescGZIP(), GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.05
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "AccountController.java"
Cohesion: 0.13
Nodes (6): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountService, LedgerEntryService

### Community 23 - "main"
Cohesion: 0.14
Nodes (16): CardRepository, EntryRepository, main(), NewServer(), NewCardRepository(), NewEntryRepository(), Service, NewService() (+8 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.22
Nodes (3): Line, BankStatementParserTest, MariScreenshotParserTest

### Community 28 - "Account Balance RPC"
Cohesion: 0.07
Nodes (3): GetCreditCardStatementRequest, GetCreditCardStatementResponse, GetLoanRequest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 31 - "accounts/[id]/+page.svelte"
Cohesion: 0.05
Nodes (34): { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total, colors, { type } (+26 more)

### Community 33 - "CreateInstallmentsRequest"
Cohesion: 0.08
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 36 - "TypeScript Config"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.07
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 43 - "accounts.ts"
Cohesion: 0.09
Nodes (40): @sveltejs/kit@^2.63.0, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails (+32 more)

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 46 - "finance.pb.go"
Cohesion: 0.08
Nodes (3): file_finance_proto_init(), init(), RecentTransaction

### Community 47 - "Spring Transaction Service"
Cohesion: 0.10
Nodes (5): RegisterFinanceEngineServer(), DeleteTransactionRequest, DeleteTransactionResponse, FinanceEngineServer, UnimplementedFinanceEngineServer

### Community 50 - "accounts/+page.svelte"
Cohesion: 0.12
Nodes (14): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, HELD, HIDDEN (+6 more)

### Community 51 - "Server"
Cohesion: 0.07
Nodes (11): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), toProtoTransaction(), toStatus(), LogPgError() (+3 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.15
Nodes (8): collectOccurrences(), scanOccurrence(), scanSchedule(), Installment, validateInstallments(), ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 57 - "transactions/[id]/+page.svelte"
Cohesion: 0.11
Nodes (12): accounts, balanced, currency, { data, form }, Draft, draft, draftBalanced, editing (+4 more)

### Community 59 - "StatementXlsxText.java"
Cohesion: 0.09
Nodes (3): Result, StatementXlsxText, StatementXlsxTextTest

### Community 60 - "ClearUserTransactionsRequest"
Cohesion: 0.12
Nodes (5): NewFinanceEngineClient(), ClearUserTransactionsRequest, ClearUserTransactionsResponse, FinanceEngineClient, financeEngineClient

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Bank"
Cohesion: 0.13
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 64 - "LedgerTable.svelte"
Cohesion: 0.19
Nodes (17): byStatement, calendarMonthKey(), {entries, billingDay, statementShift}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+9 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 68 - "Account Type Badge"
Cohesion: 0.08
Nodes (32): badge, Icon, MONEY, { name, type }, tint, active, cardStep(), go() (+24 more)

### Community 69 - "setup"
Cohesion: 0.26
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "PayablesCard.svelte"
Cohesion: 0.09
Nodes (23): cards, cents(), debts, links, months, {
        paikot,
        plain,
        paikotNow,
        plainNow,
        month,
        moves,
        accounts,
        error = ""
    }, payWindow(), soon (+15 more)

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (3): LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (15): columnOf(), COLUMNS, Flow, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode (+7 more)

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
Nodes (10): CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto (+2 more)

### Community 98 - "interest_test.go"
Cohesion: 0.23
Nodes (11): Charges(), amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday() (+3 more)

### Community 107 - "time.Time"
Cohesion: 0.12
Nodes (26): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, querier, Service (+18 more)

### Community 108 - "transactions/+page.svelte"
Cohesion: 0.15
Nodes (15): formatDate(), accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days (+7 more)

### Community 110 - ".parse"
Cohesion: 0.38
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "StatementRepository"
Cohesion: 0.23
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 113 - "routes/+page.server.ts"
Cohesion: 0.32
Nodes (11): getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), formatMonth(), actions, lastMonths(), load(), loadNetWorthHistory() (+3 more)

### Community 118 - "service_test.go"
Cohesion: 0.29
Nodes (10): Principal(), datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules() (+2 more)

### Community 119 - "MetricCard.svelte"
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

### Community 120 - "redis.go"
Cohesion: 0.27
Nodes (3): getEnv(), getEnvInt(), NewRedis()

### Community 130 - "billing_test.go"
Cohesion: 0.42
Nodes (8): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext(), TestPaikotRoll(), TestStatementDateMovesOffWeekends()

### Community 132 - "+layout.svelte"
Cohesion: 0.50
Nodes (3): Favicon (Svelte logo SVG), Svelte Logo, { children }

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 924 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **64 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `file_finance_proto_rawDescGZIP()` connect `Health Check RPC` to `Entry`, `TransactionResponse`, `GetBalanceRequest`, `Credit Statement Repository`, `PayCreditCardStatementRequest`, `GetUserTransactionsRequest`, `Pay Statement RPC`, `ImportLoanRequest`, `CreateTransactionRequest`, `Account Balance RPC`, `CreateCreditCardRequest`, `CreateInstallmentsRequest`, `Account`, `ImportBankStatementRequest`, `SetPaikotLinkRequest`, `GetMoneyFlowsRequest`, `Recent Transaction Message`, `UpdateCreditCardRequest`, `GetAccountSummaryResponse`, `finance.pb.go`, `Spring Transaction Service`, `SvelteKit Build Tooling`, `BankStatementSummary`, `Server`, `UpdateInstallmentsRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `RecordCreditCardTransactionRequest`, `ClearUserTransactionsRequest`, `StatementRow`, `file_finance_proto_rawDescGZIP`, `PayInstallmentRequest`, `DeleteLoanRequest`, `AccountType`, `ImportBankStatementResponse`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `testing.T` be split into smaller, more focused modules?**
  _Cohesion score 0.1026827012025902 - nodes in this community are weakly interconnected._
- **Why does `CreateInstallmentsRequest` connect `CreateInstallmentsRequest` to `DeleteLoanRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.09195402298850575 - nodes in this community are weakly interconnected._
- **Why does `SetPaikotLinkRequest` connect `SetPaikotLinkRequest` to `DeleteLoanRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.06994047619047619 - nodes in this community are weakly interconnected._