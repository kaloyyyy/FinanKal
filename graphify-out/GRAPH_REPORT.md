# Graph Report - FinanKal  (2026-11-17)

## Corpus Check
- 178 files · ~103,742 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: (none) 5, .iml 2, .http 1)

## Summary
- 2382 nodes · 5943 edges · 110 communities (69 shown, 41 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 161 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- testing.T
- context.Context
- gRPC Client Interfaces
- Docker Compose Services
- .GetTransaction
- context.Context
- Ledger Entries RPC
- Credit Statement RPC
- bigdecimal
- server.go
- GetBalanceRequest
- Cache Invalidation Keys
- UnimplementedFinanceEngineServer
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
- credit/service_integration_test.go
- ImportBankStatementRequest
- TypeScript Config
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- Recent Transaction Message
- billing_test.go
- GetAccountSummaryResponse
- accounts.ts
- MetricCard.svelte
- Credit Entry Repository
- main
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
- RecordCreditCardTransactionRequest
- StatementXlsxText.java
- finance_grpc.pb.go
- Spring Boot Entrypoint
- Dashboard Page Loader
- Docker gRPC Config
- LedgerTable.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- RecentTransaction
- Account Type Badge
- RegisterFinanceEngineServer
- GetLoanRequest
- SvelteKit App Types
- Kaloy SQL Script
- interest_test.go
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
- Row
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- entry
- .DeleteTransaction
- .GetRecentTransactions
- .HealthCheck
- .RecordCreditCardTransaction
- .GetPayables
- time.Time
- .GetUserTransactions
- Service
- StatementRepository
- .SetPaikotLink
- StatementXlsxTextTest.java

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 72 edges
2. `Server` - 41 edges
3. `toStatus()` - 36 edges
4. `UnimplementedFinanceEngineServer` - 36 edges
5. `FinanceEngineServer` - 35 edges
6. `parseID()` - 34 edges
7. `FinanceEngineClient` - 34 edges
8. `financeEngineClient` - 34 edges
9. `ImportBankStatementRequest` - 32 edges
10. `LedgerRepository` - 32 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `main()` --calls--> `NewServer()`  [INFERRED]
  engine-go/cmd/server/main.go → engine-go/cmd/server/server.go
- `InvalidateCreditCard()` --calls--> `CreditCardKey()`  [INFERRED]
  engine-go/internal/cache/invalidate.go → engine-go/internal/cache/keys.go
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestStatementDateMovesOffWeekends()` --calls--> `StatementDateIn()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (110 total, 41 thin omitted)

### Community 0 - "testing.T"
Cohesion: 0.19
Nodes (29): TestRecordCreditCardTransactionRequiresPurchaseDate(), Statement, date(), money(), setup(), TestAccountIsFoundByNumberOrCreated(), TestCategorisedRowGoesToItsAccountAndIsNeverATransfer(), TestChosenAccountLearnsTheNumber() (+21 more)

### Community 1 - "context.Context"
Cohesion: 0.11
Nodes (11): deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), TransactionDetail, LedgerRepository, Service, NewService(), validateEntries() (+3 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.11
Nodes (29): AccountType, accountNamed(), balanceBefore(), better(), counterpart(), deleteOpeningBalances(), deleteStatement(), existingRows() (+21 more)

### Community 3 - "Docker Compose Services"
Cohesion: 0.06
Nodes (7): NewFinanceEngineClient(), GetUserTotalRequest, GetUserTotalResponse, ImportBankStatementResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer

### Community 5 - "context.Context"
Cohesion: 0.10
Nodes (14): NewServer(), book(), booked(), dayStart(), ensureAccount(), entries(), Service, loanPayments() (+6 more)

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
Cohesion: 0.10
Nodes (3): AccountDto, RecentTransactionDto, AccountMapper

### Community 9 - "server.go"
Cohesion: 0.21
Nodes (4): validateCardRules(), last4(), kindName(), last4()

### Community 10 - "GetBalanceRequest"
Cohesion: 0.09
Nodes (3): GetBalanceRequest, GetBalanceResponse, Entry

### Community 11 - "Cache Invalidation Keys"
Cohesion: 0.11
Nodes (15): lucide-svelte@^1.0.1, area, coords, line, Point, { points = [] }, {
        transactions = []
    }, Props (+7 more)

### Community 12 - "UnimplementedFinanceEngineServer"
Cohesion: 0.08
Nodes (18): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_GetAccountSummary_Handler(), _FinanceEngine_GetBalance_Handler(), _FinanceEngine_GetCreditCardStatement_Handler(), _FinanceEngine_GetLedgerEntries_Handler() (+10 more)

### Community 13 - "Credit Statement Repository"
Cohesion: 0.07
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (5): TransactionController, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 16 - "UI Dev Dependencies"
Cohesion: 0.08
Nodes (20): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Bank (+12 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.07
Nodes (11): UserController, CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, Link, Paikot (+3 more)

### Community 18 - "TransactionResponse"
Cohesion: 0.06
Nodes (4): GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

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
Cohesion: 0.14
Nodes (6): AccountController, LedgerEntryController, LedgerEntryDto, AccountService, CreditCardService, LedgerEntryService

### Community 23 - "utils/payables.ts"
Cohesion: 0.25
Nodes (11): getMoneyFlows(), loadNetPositions(), applyPaikot(), cardLimits(), coverage(), money(), monthKey(), NetPositions (+3 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 26 - "CreateTransactionRequest"
Cohesion: 0.11
Nodes (3): _FinanceEngine_CreateTransaction_Handler(), CreateTransactionRequest, CreateTransactionResponse

### Community 28 - "Account Balance RPC"
Cohesion: 0.06
Nodes (3): GetCreditCardStatementRequest, GetCreditCardStatementResponse, AccountType

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.11
Nodes (25): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, svelte-chartjs@^4.0.1 (+17 more)

### Community 31 - "github.com/google/uuid.UUID"
Cohesion: 0.10
Nodes (14): CreditCardPaymentRequest, GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey() (+6 more)

### Community 33 - "CreateInstallmentsRequest"
Cohesion: 0.07
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 34 - "credit/service_integration_test.go"
Cohesion: 0.30
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 36 - "TypeScript Config"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.07
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 41 - "billing_test.go"
Cohesion: 0.15
Nodes (18): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext(), TestPaikotRoll(), TestStatementDateMovesOffWeekends() (+10 more)

### Community 43 - "accounts.ts"
Cohesion: 0.08
Nodes (46): @sveltejs/kit@^2.63.0, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), getUserAccounts() (+38 more)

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

### Community 46 - "main"
Cohesion: 0.14
Nodes (14): EntryRepository, loadEnvFromRepoRoot(), main(), getEnv(), getEnvInt(), NewRedis(), NewCardRepository(), NewEntryRepository() (+6 more)

### Community 48 - "SvelteKit Build Tooling"
Cohesion: 0.06
Nodes (3): GetUserAccountsRequest, GetUserAccountsResponse, Account

### Community 49 - "BankStatementSummary"
Cohesion: 0.08
Nodes (3): ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

### Community 50 - "Dashboard Summary Cards"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 51 - "Server"
Cohesion: 0.08
Nodes (14): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), TestClampLimit(), TestToStatus(), TestToStatusHidesUnexpectedErrors() (+6 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.12
Nodes (10): collectOccurrences(), scanOccurrence(), scanSchedule(), Installment, Service, NewService(), validateInstallments(), ScheduledTransaction (+2 more)

### Community 56 - "Account DTO Mapping"
Cohesion: 0.12
Nodes (14): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, HELD, HIDDEN (+6 more)

### Community 57 - "Spring App Config"
Cohesion: 0.05
Nodes (24): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+16 more)

### Community 60 - "finance_grpc.pb.go"
Cohesion: 0.12
Nodes (6): _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_GetUserAccounts_Handler(), _FinanceEngine_GetUserNetWorth_Handler(), _FinanceEngine_ListBankStatements_Handler(), _FinanceEngine_PayInstallment_Handler(), UnsafeFinanceEngineServer

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.23
Nodes (6): Amount, BankStatementParser, CardSummary, Dated, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Docker gRPC Config"
Cohesion: 0.15
Nodes (14): accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days, describe() (+6 more)

### Community 64 - "LedgerTable.svelte"
Cohesion: 0.13
Nodes (25): byStatement, calendarMonthKey(), {entries, billingDay, statementShift}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+17 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.14
Nodes (5): DateFormat, Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 68 - "Account Type Badge"
Cohesion: 0.12
Nodes (20): badge, Icon, MONEY, { name, type }, tint, active, cardStep(), go() (+12 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 73 - "interest_test.go"
Cohesion: 0.45
Nodes (9): Charges(), amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday() (+1 more)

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

### Community 82 - "google.golang.org/protobuf/runtime/protoimpl.UnknownFields"
Cohesion: 0.08
Nodes (4): file_finance_proto_init(), DeleteLoanRequest, DeleteLoanResponse, init()

### Community 84 - "grpc"
Cohesion: 0.50
Nodes (3): host, grpc, client

### Community 85 - "grpc"
Cohesion: 0.50
Nodes (3): host, grpc, client

### Community 86 - "finankal-ui SvelteKit Project"
Cohesion: 0.67
Nodes (3): finankal-ui SvelteKit Project, SvelteKit HTML Shell Template, Allow-All Crawl Policy

### Community 90 - "Row"
Cohesion: 0.50
Nodes (4): calendarDate(), daysApart(), Row, takeExisting()

### Community 91 - "lombok.Data"
Cohesion: 0.07
Nodes (10): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto (+2 more)

### Community 107 - "time.Time"
Cohesion: 0.11
Nodes (25): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink (+17 more)

### Community 111 - "Service"
Cohesion: 0.17
Nodes (5): CardRepository, CreditCardKey(), scanCard(), Service, validateCardTerms()

### Community 112 - "StatementRepository"
Cohesion: 0.27
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

## Knowledge Gaps
- **25 isolated node(s):** `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED`, `FAILED`, `MARIBANK` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 864 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `BankStatementSummary` connect `BankStatementSummary` to `GetBalanceRequest`, `GetAccountSummaryResponse`, `SvelteKit Build Tooling`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **What connects `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.1076923076923077 - nodes in this community are weakly interconnected._
- **Why does `GetCreditCardStatementResponse` connect `Account Balance RPC` to `GetBalanceRequest`, `GetAccountSummaryResponse`, `UnimplementedFinanceEngineServer`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.11416490486257928 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementRequest` connect `ImportBankStatementRequest` to `Docker Compose Services`, `GetBalanceRequest`, `GetAccountSummaryResponse`, `UnimplementedFinanceEngineServer`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `Docker Compose Services` be split into smaller, more focused modules?**
  _Cohesion score 0.05673758865248227 - nodes in this community are weakly interconnected._