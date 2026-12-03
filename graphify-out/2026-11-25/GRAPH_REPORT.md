# Graph Report - FinanKal  (2026-11-25)

## Corpus Check
- 198 files · ~118,132 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2602 nodes · 6340 edges · 130 communities (69 shown, 61 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 331 edges (avg confidence: 0.79)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9a3bd333`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Account
- context.Context
- gRPC Client Interfaces
- github.com/google/uuid.UUID
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- UserController.java
- Ledger Entries RPC
- Credit Statement RPC
- AccountDeadlines.svelte
- testing.T
- GetBalanceRequest
- ForecastCharts.svelte
- finance_grpc.pb.go
- Credit Statement Repository
- Spring DTO Mappers
- MetricCard.svelte
- StatementImportService
- Create Credit Card RPC
- api/accounts.ts
- Spring Transaction Requests
- Health Check RPC
- Pay Statement RPC
- AccountController.java
- InvalidateCreditCard
- Get Transaction RPC
- ImportLoanRequest
- UnimplementedFinanceEngineServer
- User Transactions RPC
- Account Balance RPC
- Create Credit Card DTOs
- import/+page.svelte
- accounts/[id]/+page.svelte
- CreateCreditCardRequest
- CreateInstallmentsRequest
- StatementCsvText
- ImportBankStatementRequest
- devDependencies
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- PayCreditCardStatementRequest
- UpdateCreditCardRequest
- GetAccountSummaryResponse
- transactions.ts
- bigdecimal
- Credit Entry Repository
- finance.pb.go
- Spring Transaction Service
- FinanceEngineServer
- BankStatementSummary
- utils/payables.ts
- Server
- UpdateInstallmentsRequest
- google.golang.org/protobuf/reflect/protoreflect.Message
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- AccountsPanel.svelte
- TransactionDrawer.svelte
- RecordCreditCardTransactionRequest
- StatementXlsxText.java
- ClearUserTransactionsRequest
- Spring Boot Entrypoint
- Dashboard Page Loader
- Bank
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- accounts/[id]/+page.svelte
- fixture
- GlobalExceptionHandler.java
- SvelteKit App Types
- Kaloy SQL Script
- file_finance_proto_rawDescGZIP
- transactions/[id]/+page.svelte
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
- netPosition.ts
- .listStatements
- time.Time
- transactions/+page.svelte
- .parse
- Bill
- GetUserAccountsResponse
- StatementImageText.java
- PayablesCard.svelte
- main
- routes/+page.server.ts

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
10. `setup()` - 32 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestClampLimit()` --calls--> `clampLimit()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go
- `TestToStatus()` --calls--> `toStatus()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go
- `TestToStatusHidesUnexpectedErrors()` --calls--> `toStatus()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go
- `TestAllocatePayments()` --calls--> `AllocatePayments()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/bills.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (130 total, 61 thin omitted)

### Community 1 - "context.Context"
Cohesion: 0.11
Nodes (8): deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), TransactionDetail, LedgerRepository, Service, NewService(), validateEntries()

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.09
Nodes (41): AccountType, TestLearnedCategoryNeedsAClearMajority(), accountNamed(), alike(), alnum(), balanceBefore(), better(), categoryFor() (+33 more)

### Community 3 - "github.com/google/uuid.UUID"
Cohesion: 0.10
Nodes (15): CreditCardPaymentRequest, GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), CreditCardKey() (+7 more)

### Community 4 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.06
Nodes (4): GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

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

### Community 8 - "AccountDeadlines.svelte"
Cohesion: 0.09
Nodes (14): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+6 more)

### Community 9 - "testing.T"
Cohesion: 0.05
Nodes (89): fixture, loadEnvFromRepoRoot(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), getEnv(), getEnvInt() (+81 more)

### Community 11 - "ForecastCharts.svelte"
Cohesion: 0.21
Nodes (6): { history = [], spending = [] }, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth(), SCENARIOS

### Community 12 - "finance_grpc.pb.go"
Cohesion: 0.08
Nodes (36): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+28 more)

### Community 13 - "Credit Statement Repository"
Cohesion: 0.07
Nodes (3): TransactionEntry, UpdateTransactionRequest, UpdateTransactionResponse

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.09
Nodes (7): TransactionController, CreateTransactionRequestDto, RecentTransactionDto, TransactionDto, AccountMapper, TransactionMapper, TransactionService

### Community 15 - "MetricCard.svelte"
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

### Community 16 - "StatementImportService"
Cohesion: 0.17
Nodes (10): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, Screenshot (+2 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (3): UserController, Link, UserService

### Community 18 - "api/accounts.ts"
Cohesion: 0.17
Nodes (19): CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), LoanDetails, updateCreditCard(), updateLoanDetails() (+11 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "Health Check RPC"
Cohesion: 0.07
Nodes (3): GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.05
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "AccountController.java"
Cohesion: 0.13
Nodes (6): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountService, LedgerEntryService

### Community 23 - "InvalidateCreditCard"
Cohesion: 0.11
Nodes (15): book(), booked(), dayStart(), ensureAccount(), entries(), Service, loanPayments(), NewService() (+7 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.22
Nodes (3): Line, BankStatementParserTest, MariScreenshotParserTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 31 - "accounts/[id]/+page.svelte"
Cohesion: 0.11
Nodes (14): area, coords, line, Point, { points = [] }, {
        transactions = []
    }, Props, {
        title,
        value,
        description,
        icon: Icon,
        variant = "default"
    } (+6 more)

### Community 32 - "CreateCreditCardRequest"
Cohesion: 0.08
Nodes (3): CreateCreditCardRequest, CreateCreditCardResponse, GetLoanRequest

### Community 33 - "CreateInstallmentsRequest"
Cohesion: 0.08
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 36 - "devDependencies"
Cohesion: 0.08
Nodes (24): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+16 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.08
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 43 - "transactions.ts"
Cohesion: 0.12
Nodes (21): getUserAccounts(), clearUserTransactions(), createTransaction(), deleteTransaction(), getTransaction(), getUserTransactions(), rejection(), Transaction (+13 more)

### Community 44 - "bigdecimal"
Cohesion: 0.06
Nodes (10): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, Paikot, PayableDto, Key (+2 more)

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 46 - "finance.pb.go"
Cohesion: 0.08
Nodes (3): file_finance_proto_init(), init(), RecentTransaction

### Community 48 - "FinanceEngineServer"
Cohesion: 0.10
Nodes (6): NewFinanceEngineClient(), FinanceEngineClient, financeEngineClient, GetUserTotalRequest, GetUserTotalResponse, UnimplementedFinanceEngineServer

### Community 50 - "utils/payables.ts"
Cohesion: 0.07
Nodes (31): active, picked, { slides }, largest, lines, sides, {
        tile,
        slices = {}
    }, { tile, large = false } (+23 more)

### Community 51 - "Server"
Cohesion: 0.08
Nodes (11): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), toProtoTransaction(), toStatus(), LogPgError() (+3 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.10
Nodes (12): NewServer(), collectOccurrences(), scanOccurrence(), scanSchedule(), Installment, Service, NewService(), validateInstallments() (+4 more)

### Community 56 - "AccountsPanel.svelte"
Cohesion: 0.15
Nodes (13): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, Account (+5 more)

### Community 57 - "TransactionDrawer.svelte"
Cohesion: 0.08
Nodes (22): amount, busy, close(), closed(), detail, dialog, docked, editing (+14 more)

### Community 59 - "StatementXlsxText.java"
Cohesion: 0.09
Nodes (3): Result, StatementXlsxText, StatementXlsxTextTest

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Bank"
Cohesion: 0.13
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.17
Nodes (17): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+9 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "accounts/[id]/+page.svelte"
Cohesion: 0.10
Nodes (23): badge, Icon, MONEY, { name, type }, tint, bankBackground(), bankBadge(), Brand (+15 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 73 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (3): file_finance_proto_rawDescGZIP(), Entry, StatementRow

### Community 74 - "transactions/[id]/+page.svelte"
Cohesion: 0.20
Nodes (6): balanced, currency, { data, form }, editing, totalCredit, totalDebit

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (3): LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.13
Nodes (14): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+6 more)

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

### Community 98 - "netPosition.ts"
Cohesion: 0.33
Nodes (8): getMoneyFlows(), getPayables(), loadNetPositions(), Flow, applyPaikot(), cardLimits(), netPositions(), load()

### Community 107 - "time.Time"
Cohesion: 0.08
Nodes (32): BillingCycle, CardOwing, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink, CalculateBillingCycle(), CalculateDueDate() (+24 more)

### Community 108 - "transactions/+page.svelte"
Cohesion: 0.16
Nodes (13): accountsById, amountTone, clearing, { data, form }, dayKey(), days, describe(), Direction (+5 more)

### Community 110 - ".parse"
Cohesion: 0.38
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "Bill"
Cohesion: 0.26
Nodes (9): Bill, CardPayment, querier, Service, AllocatePayments(), SettleInstallmentsTx(), UpsertBillTx(), userBills() (+1 more)

### Community 119 - "PayablesCard.svelte"
Cohesion: 0.09
Nodes (26): cards, cents(), debts, links, months, {
        paikot,
        plain,
        paikotNow,
        plainNow,
        month,
        moves,
        accounts,
        error = ""
    }, payWindow(), soon (+18 more)

### Community 120 - "main"
Cohesion: 0.12
Nodes (15): CardRepository, CreditCardStatement, EntryRepository, StatementRepository, StatementStatus, main(), NewCardRepository(), NewEntryRepository() (+7 more)

### Community 132 - "routes/+page.server.ts"
Cohesion: 0.32
Nodes (11): getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), formatMonth(), actions, lastMonths(), load(), loadNetWorthHistory() (+3 more)

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 955 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **61 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `CreateInstallmentsRequest` connect `CreateInstallmentsRequest` to `DeleteLoanRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `finance.pb.go`, `Spring Transaction Service`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Account` be split into smaller, more focused modules?**
  _Cohesion score 0.06439393939393939 - nodes in this community are weakly interconnected._
- **Why does `GetUserTotalResponse` connect `FinanceEngineServer` to `DeleteLoanRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `finance.pb.go`, `Spring Transaction Service`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.11336032388663968 - nodes in this community are weakly interconnected._
- **Why does `file_finance_proto_rawDescGZIP()` connect `file_finance_proto_rawDescGZIP` to `Account`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `GetBalanceRequest`, `Credit Statement Repository`, `Health Check RPC`, `Pay Statement RPC`, `ImportLoanRequest`, `UnimplementedFinanceEngineServer`, `Account Balance RPC`, `CreateCreditCardRequest`, `CreateInstallmentsRequest`, `ImportBankStatementRequest`, `SetPaikotLinkRequest`, `GetMoneyFlowsRequest`, `PayCreditCardStatementRequest`, `UpdateCreditCardRequest`, `GetAccountSummaryResponse`, `finance.pb.go`, `Spring Transaction Service`, `FinanceEngineServer`, `BankStatementSummary`, `Server`, `UpdateInstallmentsRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `RecordCreditCardTransactionRequest`, `ClearUserTransactionsRequest`, `file_finance_proto_rawDescGZIP`, `PayInstallmentRequest`, `DeleteLoanRequest`, `AccountType`, `GetUserAccountsResponse`?**
  _High betweenness centrality (0.011) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.08672659968270756 - nodes in this community are weakly interconnected._