# Graph Report - FinanKal  (2026-12-03)

## Corpus Check
- 198 files · ~122,923 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2608 nodes · 6623 edges · 114 communities (73 shown, 41 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- accounts/[id]/+page.svelte
- context.Context
- gRPC Client Interfaces
- .OpenBills
- CreateTransactionRequest
- testing.T
- Ledger Entries RPC
- Credit Statement RPC
- Account
- main.go
- TransactionResponse
- InvalidateCreditCard
- github.com/shopspring/decimal.Decimal
- TransactionEntry
- Spring DTO Mappers
- PaikotCard.svelte
- main
- Create Credit Card RPC
- PayablesCard.svelte
- Spring Transaction Requests
- LedgerEntry
- Pay Statement RPC
- UserController.java
- credit/service_integration_test.go
- Get Transaction RPC
- finance.pb.go
- context.Context
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- transactions.ts
- CreateCreditCardRequest
- Installment
- StatementCsvText
- ImportBankStatementRequest
- devDependencies
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- service_test.go
- UpdateCreditCardRequest
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- api/accounts.ts
- Credit Entry Repository
- RecordCreditCardTransactionRequest
- transactions/+page.svelte
- Server
- GetBalanceRequest
- Bank
- CreditCard
- UpdateInstallmentsRequest
- finance.pb.go
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- routes/+page.server.ts
- TransactionEditForm.svelte
- billing_test.go
- StatementXlsxTextTest.java
- transactions/[id]/+page.svelte
- Spring Boot Entrypoint
- Dashboard Page Loader
- names_test.go
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- GlobalExceptionHandler.java
- GetLoanRequest
- ClearUserTransactionsRequest
- svelte
- SvelteKit App Types
- Kaloy SQL Script
- RecentTransaction
- finance.GetRecentTransactionsRequest
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- bigdecimal
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- redis.go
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
- StatementXlsxText
- google.golang.org/protobuf/reflect/protoreflect.Message
- ForecastCharts.svelte
- checkEdit
- entry
- StatementImportController.java
- PayCreditCardStatementRequest
- MayaScreenshotParserTest.java
- FinanceEngineServer
- accounts/+page.svelte
- MariScreenshotParser
- DeleteTransactionRequest
- StatementImportController.java
- ImportLoanRequest
- migrate_to_cloud.sh
- BankStatementSummary

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 74 edges
2. `Server` - 41 edges
3. `Line` - 38 edges
4. `UnimplementedFinanceEngineServer` - 37 edges
5. `toStatus()` - 36 edges
6. `FinanceEngineServer` - 36 edges
7. `FinanceEngineClient` - 35 edges
8. `financeEngineClient` - 35 edges
9. `parseID()` - 34 edges
10. `LedgerRepository` - 33 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `main()` --calls--> `NewServer()`  [INFERRED]
  engine-go/cmd/server/main.go → engine-go/cmd/server/server.go
- `TestToStatus()` --calls--> `toStatus()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go
- `TestToStatusHidesUnexpectedErrors()` --calls--> `toStatus()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go
- `TestClampLimit()` --calls--> `clampLimit()`  [INFERRED]
  engine-go/cmd/server/server_test.go → engine-go/cmd/server/server.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (114 total, 41 thin omitted)

### Community 0 - "accounts/[id]/+page.svelte"
Cohesion: 0.09
Nodes (25): badge, Icon, MONEY, { name, type }, tint, lines, bankBackground(), bankBadge() (+17 more)

### Community 1 - "context.Context"
Cohesion: 0.06
Nodes (26): CreditCardPaymentRequest, GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), CreditCardKey() (+18 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.09
Nodes (33): accountNamed(), alike(), balanceBefore(), better(), categoryFor(), categoryRules(), counterpart(), deleteOpeningBalances() (+25 more)

### Community 3 - ".OpenBills"
Cohesion: 0.25
Nodes (8): Bill, CardPayment, querier, AllocatePayments(), SettleInstallmentsTx(), UpsertBillTx(), userBills(), userCardPayments()

### Community 5 - "testing.T"
Cohesion: 0.19
Nodes (35): TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), date(), money(), setup(), TestAccountIsFoundByNumberOrCreated() (+27 more)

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

### Community 8 - "Account"
Cohesion: 0.07
Nodes (3): GetUserAccountsRequest, GetUserAccountsResponse, Account

### Community 10 - "TransactionResponse"
Cohesion: 0.06
Nodes (4): GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 11 - "InvalidateCreditCard"
Cohesion: 0.12
Nodes (20): deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), book(), booked(), dayStart(), ensureAccount(), entries() (+12 more)

### Community 12 - "github.com/shopspring/decimal.Decimal"
Cohesion: 0.12
Nodes (21): Paikot, PaikotLink, validateCardRules(), validateCardTerms(), AccountType, asked(), Charges(), covered() (+13 more)

### Community 13 - "TransactionEntry"
Cohesion: 0.07
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (5): TransactionController, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "PaikotCard.svelte"
Cohesion: 0.09
Nodes (18): { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total, cards, cents() (+10 more)

### Community 16 - "main"
Cohesion: 0.11
Nodes (16): CardRepository, CreditCardStatement, EntryRepository, StatementRepository, StatementStatus, loadEnvFromRepoRoot(), main(), NewCardRepository() (+8 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (8): UserController, CreateInstallmentsRequestDto, Installment, LoanDetailsDto, Link, Paikot, PayableDto, UserService

### Community 18 - "PayablesCard.svelte"
Cohesion: 0.10
Nodes (26): cardPlans, dueNextMonth, dues, forecastPositions, nextInstallments, planDues(), plansReady, {
        thisMonth,
        nextMonth,
        monthAfter,
        positions,
        paikot,
        paikotThisMonth,
        paikotMonth,
        paikotMoves,
        paikotError = "",
        cardLimits,
        accounts,
        userId
    } (+18 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "LedgerEntry"
Cohesion: 0.07
Nodes (4): file_finance_proto_rawDescGZIP(), GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.05
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "UserController.java"
Cohesion: 0.12
Nodes (6): AccountController, LedgerEntryController, LedgerEntryDto, AccountService, CreditCardService, LedgerEntryService

### Community 23 - "credit/service_integration_test.go"
Cohesion: 0.30
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 25 - "finance.pb.go"
Cohesion: 0.10
Nodes (3): file_finance_proto_init(), init(), Entry

### Community 26 - "context.Context"
Cohesion: 0.06
Nodes (35): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+27 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.23
Nodes (3): Line, BankStatementParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 31 - "transactions.ts"
Cohesion: 0.10
Nodes (19): area, coords, line, Point, { points = [] }, {
        transactions = []
    }, createTransaction(), deleteTransaction() (+11 more)

### Community 33 - "Installment"
Cohesion: 0.07
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 35 - "ImportBankStatementRequest"
Cohesion: 0.04
Nodes (3): ImportBankStatementRequest, ImportBankStatementResponse, StatementRow

### Community 36 - "devDependencies"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.07
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "service_test.go"
Cohesion: 0.17
Nodes (19): amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday(), TestLeftWithoutInterestAndOnSchedule() (+11 more)

### Community 41 - "UpdateCreditCardRequest"
Cohesion: 0.09
Nodes (3): _FinanceEngine_UpdateCreditCard_Handler(), UpdateCreditCardRequest, UpdateCreditCardResponse

### Community 43 - "api/accounts.ts"
Cohesion: 0.06
Nodes (44): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, Account (+36 more)

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 47 - "transactions/+page.svelte"
Cohesion: 0.09
Nodes (22): Favicon (Svelte logo SVG), Svelte Logo, active, isNew, navItems, current, { data, children }, { children } (+14 more)

### Community 48 - "Server"
Cohesion: 0.15
Nodes (9): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), toProtoTransaction(), toStatus(), LogPgError() (+1 more)

### Community 50 - "Bank"
Cohesion: 0.13
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 51 - "CreditCard"
Cohesion: 0.13
Nodes (22): BillingCycle, CardOwing, CreditCard, CreditCardTransactionRequest, CalculateBillingCycle(), CalculateDueDate(), CalculateStartDate(), CalculateStatementDate() (+14 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.12
Nodes (10): NewServer(), collectOccurrences(), Payable, scanOccurrence(), scanSchedule(), Service, NewService(), ScheduledTransaction (+2 more)

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.26
Nodes (14): month(), getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), formatMonth(), actions, lastMonths(), lastWeeks() (+6 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.05
Nodes (36): @sveltejs/kit@^2.63.0, amount, busy, close(), closed(), detail, dialog, docked (+28 more)

### Community 58 - "billing_test.go"
Cohesion: 0.20
Nodes (10): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext(), TestPaikotRoll(), TestStatementDateMovesOffWeekends() (+2 more)

### Community 60 - "transactions/[id]/+page.svelte"
Cohesion: 0.15
Nodes (7): { title, description, children }, balanced, currency, { data, form }, editing, totalCredit, totalDebit

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "names_test.go"
Cohesion: 0.22
Nodes (9): TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), alnum(), learnedCategories(), learnedKey(), mentions(), names() (+1 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.20
Nodes (15): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+7 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 70 - "svelte"
Cohesion: 0.33
Nodes (5): svelte@^5.56.1, account, loading, AccountDto, svelte

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (3): LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (16): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+8 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 78 - "bigdecimal"
Cohesion: 0.14
Nodes (5): AccountDto, CreditCardTermsDto, MoneyFlowDto, RecentTransactionDto, AccountMapper

### Community 79 - "Go Module"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 81 - "com.finankal:finankal"
Cohesion: 0.38
Nodes (3): dev.sh script, start(), t()

### Community 82 - "redis.go"
Cohesion: 0.47
Nodes (3): getEnv(), getEnvInt(), NewRedis()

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

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.19
Nodes (7): Flow, { history = [], spending = [], gains = [], weeklyGains = [] }, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth(), SCENARIOS

### Community 103 - "StatementImportController.java"
Cohesion: 0.17
Nodes (10): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, Screenshot (+2 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "FinanceEngineServer"
Cohesion: 0.09
Nodes (6): NewFinanceEngineClient(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer

### Community 116 - "accounts/+page.svelte"
Cohesion: 0.07
Nodes (27): active, picked, { slides }, largest, sides, {
        tile,
        slices = {}
    }, { tile, large = false }, net (+19 more)

### Community 131 - "MariScreenshotParser"
Cohesion: 0.36
Nodes (4): Key, MariScreenshotParser, Partial, MariScreenshotParserTest

### Community 167 - "BankStatementSummary"
Cohesion: 0.06
Nodes (3): ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

## Knowledge Gaps
- **25 isolated node(s):** `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED`, `FAILED`, `MARIBANK` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 942 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ImportBankStatementRequest` connect `ImportBankStatementRequest` to `DeleteTransactionRequest`, `file_finance_proto_rawDescGZIP`, `FinanceEngineServer`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `context.Context`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **What connects `com.finankal:api-spring`, `IMPORTED`, `ALREADY_IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `accounts/[id]/+page.svelte` be split into smaller, more focused modules?**
  _Cohesion score 0.08620689655172414 - nodes in this community are weakly interconnected._
- **Why does `GetLoanRequest` connect `GetLoanRequest` to `DeleteTransactionRequest`, `file_finance_proto_rawDescGZIP`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `context.Context`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.05854049719326383 - nodes in this community are weakly interconnected._
- **Why does `GetUserTotalResponse` connect `FinanceEngineServer` to `DeleteTransactionRequest`, `file_finance_proto_rawDescGZIP`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `context.Context`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.0858843537414966 - nodes in this community are weakly interconnected._