# Graph Report - FinanKal  (2026-11-12)

## Corpus Check
- 176 files · ~101,323 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: (none) 5, .iml 2, .http 1)

## Summary
- 2393 nodes · 5873 edges · 129 communities (67 shown, 62 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 355 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `73a88bf4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- github.com/google/uuid.UUID
- gRPC Client Interfaces
- Docker Compose Services
- TransactionResponse
- time.Time
- Ledger Entries RPC
- Credit Statement RPC
- bigdecimal
- InvalidateTransaction
- GetBalanceRequest
- Cache Invalidation Keys
- Spring User Transactions
- Credit Statement Repository
- Spring DTO Mappers
- testing.T
- UI Dev Dependencies
- Create Credit Card RPC
- accounts.ts
- Spring Transaction Requests
- Health Check RPC
- Pay Statement RPC
- Spring Credit Card API
- GetPayablesResponse
- Get Transaction RPC
- ImportLoanRequest
- RecordCreditCardTransactionRequest
- User Transactions RPC
- Account Balance RPC
- Create Credit Card DTOs
- UpdateInstallmentsRequest
- context.Context
- StatementXlsxText.java
- CreateCreditCardRequest
- CreateTransactionRequest
- ImportBankStatementRequest
- TypeScript Config
- Server
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- Recent Transaction Message
- LoanDetails
- GetAccountSummaryResponse
- transactions.ts
- MetricCard.svelte
- Credit Entry Repository
- UI Transactions API
- Spring Transaction Service
- SvelteKit Build Tooling
- BankStatementSummary
- Dashboard Summary Cards
- counterpart
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- google.golang.org/protobuf/reflect/protoreflect.Message
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- Account DTO Mapping
- Spring App Config
- UpdateInstallmentsResponse
- Spring Boot Entrypoint
- Dashboard Page Loader
- Docker gRPC Config
- LedgerTable.svelte
- Recent Transactions Query
- Prettier Config
- UI Static Docs
- Account Type Badge
- UI Transaction Types
- .unionBankCardSheetReadsLikeItsPdf
- SvelteKit App Types
- Kaloy SQL Script
- Test Data SQL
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
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- CardRepository
- billing_test.go
- CreateInstallmentsRequest
- main
- StatementRepository
- file_finance_proto_rawDescGZIP
- credit/service_integration_test.go
- interest_test.go
- service_test.go
- StatementXlsxTextTest.java
- BankStatementDto.java

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 72 edges
2. `Server` - 40 edges
3. `UnimplementedFinanceEngineServer` - 36 edges
4. `FinanceEngineServer` - 35 edges
5. `toStatus()` - 35 edges
6. `FinanceEngineClient` - 34 edges
7. `financeEngineClient` - 34 edges
8. `parseID()` - 33 edges
9. `LedgerRepository` - 32 edges
10. `ImportBankStatementRequest` - 31 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go
- `TestAllocatePayments()` --calls--> `AllocatePayments()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/bills.go
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestCalculateDueDateRules()` --calls--> `CalculateDueDate()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (129 total, 62 thin omitted)

### Community 1 - "github.com/google/uuid.UUID"
Cohesion: 0.07
Nodes (17): fixture, GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey() (+9 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.10
Nodes (24): AccountType, accountNamed(), balanceBefore(), deleteOpeningBalances(), deleteStatement(), insertStatement(), insertTransaction(), lockAccount() (+16 more)

### Community 3 - "Docker Compose Services"
Cohesion: 0.08
Nodes (9): UnimplementedFinanceEngineServer, NewFinanceEngineClient(), RegisterFinanceEngineServer(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer (+1 more)

### Community 4 - "TransactionResponse"
Cohesion: 0.07
Nodes (5): toProtoTransaction(), GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 5 - "time.Time"
Cohesion: 0.08
Nodes (42): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink (+34 more)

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
Nodes (3): LoanDetailsDto, MoneyFlowDto, DateFormat

### Community 9 - "InvalidateTransaction"
Cohesion: 0.15
Nodes (9): CreditCardPaymentRequest, EntryRepository, deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), CreditCardKey(), Service, NewService() (+1 more)

### Community 11 - "Cache Invalidation Keys"
Cohesion: 0.07
Nodes (24): badge, Icon, MONEY, { name, type }, tint, area, coords, line (+16 more)

### Community 12 - "Spring User Transactions"
Cohesion: 0.11
Nodes (33): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+25 more)

### Community 13 - "Credit Statement Repository"
Cohesion: 0.08
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.08
Nodes (6): TransactionController, CreateTransactionRequestDto, RecentTransactionDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "testing.T"
Cohesion: 0.10
Nodes (31): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), entry(), TestValidateEntries(), date(), money(), setup() (+23 more)

### Community 16 - "UI Dev Dependencies"
Cohesion: 0.16
Nodes (9): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, StatementImportService (+1 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.07
Nodes (7): UserController, CreateInstallmentsRequestDto, Installment, Link, Paikot, PayableDto, UserService

### Community 18 - "accounts.ts"
Cohesion: 0.17
Nodes (19): deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), LoanDetails, updateLoanDetails(), api() (+11 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "Health Check RPC"
Cohesion: 0.07
Nodes (4): file_finance_proto_rawDescGZIP(), GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 22 - "Spring Credit Card API"
Cohesion: 0.11
Nodes (8): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountMapper, AccountService, CreditCardService, LedgerEntryService

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 31 - "context.Context"
Cohesion: 0.11
Nodes (3): LedgerRepository, Entry, EntryType

### Community 35 - "ImportBankStatementRequest"
Cohesion: 0.05
Nodes (6): parseAmount(), parseOptionalAmount(), ImportBankStatementRequest, ImportBankStatementResponse, SetPaikotLinkRequest, SetPaikotLinkResponse

### Community 36 - "TypeScript Config"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 37 - "Server"
Cohesion: 0.17
Nodes (10): NewServer(), Service, NewService(), validateInstallments(), userStatements(), Service, NewService(), Installment (+2 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.09
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 41 - "LoanDetails"
Cohesion: 0.17
Nodes (5): TestToStatus(), TestToStatusHidesUnexpectedErrors(), toStatus(), GetLoanRequest, LogPgError()

### Community 43 - "transactions.ts"
Cohesion: 0.14
Nodes (20): @sveltejs/kit@^2.63.0, getUserAccounts(), clearUserTransactions(), createTransaction(), deleteTransaction(), getTransaction(), getUserTransactions(), rejection() (+12 more)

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

### Community 46 - "UI Transactions API"
Cohesion: 0.15
Nodes (3): parseID(), ClearUserTransactionsRequest, ClearUserTransactionsResponse

### Community 48 - "SvelteKit Build Tooling"
Cohesion: 0.10
Nodes (3): GetUserAccountsRequest, GetUserAccountsResponse, Account

### Community 49 - "BankStatementSummary"
Cohesion: 0.07
Nodes (3): ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

### Community 50 - "Dashboard Summary Cards"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 51 - "counterpart"
Cohesion: 0.47
Nodes (5): better(), counterpart(), names(), transferFee(), transferCandidate

### Community 54 - "ScheduleRepository"
Cohesion: 0.12
Nodes (10): collectOccurrences(), scanOccurrence(), scanSchedule(), datesInWindow(), generateDates(), generateMonthlyDates(), Payable, ScheduledTransaction (+2 more)

### Community 56 - "Account DTO Mapping"
Cohesion: 0.10
Nodes (21): getRecentTransactions(), getUserFinancialSummary(), formatMonth(), parts, positionTiles(), slicesByAccount(), accounts, barTotal (+13 more)

### Community 57 - "Spring App Config"
Cohesion: 0.05
Nodes (24): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], error = "" }, next, paying, plans, today, total (+16 more)

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.24
Nodes (6): Amount, BankStatementParser, CardSummary, Dated, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Docker gRPC Config"
Cohesion: 0.13
Nodes (17): payWindow(), Transaction, formatDate(), accountsById, amountTone, clearing, { data, form }, dayKey() (+9 more)

### Community 64 - "LedgerTable.svelte"
Cohesion: 0.29
Nodes (13): byStatement, calendarMonthKey(), {entries, billingDay, statementShift}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+5 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "Prettier Config"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "UI Static Docs"
Cohesion: 0.08
Nodes (3): file_finance_proto_init(), init(), RecentTransaction

### Community 68 - "Account Type Badge"
Cohesion: 0.11
Nodes (26): active, cardStep(), go(), onScroll(), { slides }, lines, meter, {
        tile,
        slices = {}
    } (+18 more)

### Community 69 - "UI Transaction Types"
Cohesion: 0.15
Nodes (9): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MAYA, UNIONBANK (+1 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "PayablesCard.svelte"
Cohesion: 0.07
Nodes (27): colors, { type }, { accounts = [] }, icons, visible, { tile, large = false }, cards, debts (+19 more)

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (4): parseDate(), LoanDetails, UpdateLoanRequest, UpdateLoanResponse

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
Nodes (11): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto (+3 more)

### Community 108 - "billing_test.go"
Cohesion: 0.42
Nodes (8): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext(), TestPaikotRoll(), TestStatementDateMovesOffWeekends()

### Community 109 - "CreateInstallmentsRequest"
Cohesion: 0.06
Nodes (4): CreateInstallmentsRequest, CreateInstallmentsResponse, PayCreditCardStatementRequest, PayCreditCardStatementResponse

### Community 111 - "main"
Cohesion: 0.16
Nodes (14): loadEnvFromRepoRoot(), main(), getEnv(), getEnvInt(), NewRedis(), NewCardRepository(), NewEntryRepository(), NewStatementRepository() (+6 more)

### Community 112 - "StatementRepository"
Cohesion: 0.25
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 114 - "credit/service_integration_test.go"
Cohesion: 0.34
Nodes (14): amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure(), TestCreditLimitIsEnforced() (+6 more)

### Community 115 - "interest_test.go"
Cohesion: 0.45
Nodes (9): Charges(), amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday() (+1 more)

### Community 117 - "service_test.go"
Cohesion: 0.33
Nodes (7): Principal(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules(), TestPrincipal(), TestValidateInstallments()

## Knowledge Gaps
- **24 isolated node(s):** `MARIBANK`, `BDO`, `MAYA`, `GCASH`, `GOTYME` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 823 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **62 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `counterpart()` connect `counterpart` to `statement/service.go`, `github.com/google/uuid.UUID`, `gRPC Client Interfaces`, `time.Time`, `Spring User Transactions`?**
  _High betweenness centrality (0.198) - this node is a cross-community bridge._
- **What connects `MARIBANK`, `BDO`, `MAYA` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `github.com/google/uuid.UUID` be split into smaller, more focused modules?**
  _Cohesion score 0.07477288609364081 - nodes in this community are weakly interconnected._
- **Why does `GetCreditCardStatementResponse` connect `Account Balance RPC` to `SvelteKit Build Tooling`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `UI Static Docs`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`?**
  _High betweenness centrality (0.026) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.09841269841269841 - nodes in this community are weakly interconnected._
- **Why does `transferFee()` connect `counterpart` to `statement/service.go`, `time.Time`?**
  _High betweenness centrality (0.024) - this node is a cross-community bridge._
- **Should `Docker Compose Services` be split into smaller, more focused modules?**
  _Cohesion score 0.07973421926910298 - nodes in this community are weakly interconnected._