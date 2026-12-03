# Graph Report - FinanKal  (2026-12-03)

## Corpus Check
- 198 files · ~123,003 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2611 nodes · 6628 edges · 119 communities (74 shown, 45 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 205 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e690e130`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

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
- github.com/google/uuid.UUID
- main
- Create Credit Card RPC
- PayablesCard.svelte
- Spring Transaction Requests
- LedgerEntry
- Pay Statement RPC
- UserController.java
- GetPayablesResponse
- Get Transaction RPC
- finance.pb.go
- finance_grpc.pb.go
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- currency.ts
- CreateCreditCardRequest
- Installment
- StatementCsvText
- ImportBankStatementRequest
- devDependencies
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- UnimplementedFinanceEngineServer
- UpdateCreditCardRequest
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- api/accounts.ts
- bigdecimal
- Credit Entry Repository
- StatementRepository
- transactions/+page.svelte
- Server
- google.golang.org/grpc.UnaryServerInterceptor
- Bank
- CreditCard
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- finance.pb.go
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- routes/+page.server.ts
- TransactionEditForm.svelte
- .CreateInstallments
- .CreateTransaction
- transactions/[id]/+page.svelte
- Spring Boot Entrypoint
- Dashboard Page Loader
- .DeleteInstallments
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
- UserService.java
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- .GetBalance
- MainApplication.java
- grpc
- grpc
- finankal-ui SvelteKit Project
- transaction.ts
- prettier.config.js
- app.d.ts
- .GetCreditCardStatement
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- StatementXlsxText
- google.golang.org/protobuf/reflect/protoreflect.Message
- ForecastCharts.svelte
- .GetLedgerEntries
- .GetUserTotalDebit
- StatementImportController.java
- .GetUserTransactions
- .ImportBankStatement
- .ImportLoan
- .PayCreditCardStatement
- PayCreditCardStatementRequest
- .RecordCreditCardTransaction
- MayaScreenshotParserTest.java
- .UpdateInstallments
- FinanceEngineServer
- .UpdateLoan
- .UpdateTransaction
- MariScreenshotParser
- DeleteTransactionRequest
- migrate_to_cloud.sh
- BankStatementSummary

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 74 edges
2. `Server` - 41 edges
3. `Line` - 38 edges
4. `UnimplementedFinanceEngineServer` - 37 edges
5. `FinanceEngineServer` - 36 edges
6. `toStatus()` - 36 edges
7. `FinanceEngineClient` - 35 edges
8. `financeEngineClient` - 35 edges
9. `parseID()` - 34 edges
10. `LedgerRepository` - 33 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `month()` --calls--> `formatMonth()`  [EXTRACTED]
  finankal-ui/src/lib/components/dashboard/PayablesCard.svelte → finankal-ui/src/lib/utils/date.ts
- `InvalidateCreditCard()` --calls--> `CreditCardKey()`  [INFERRED]
  engine-go/internal/cache/invalidate.go → engine-go/internal/cache/keys.go
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go
- `TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal()` --calls--> `Charges()`  [INFERRED]
  engine-go/internal/loan/interest_test.go → engine-go/internal/loan/interest.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (119 total, 45 thin omitted)

### Community 0 - "accounts/[id]/+page.svelte"
Cohesion: 0.08
Nodes (27): lucide-svelte@^1.0.1, badge, Icon, MONEY, { name, type }, tint, largest, lines (+19 more)

### Community 1 - "context.Context"
Cohesion: 0.09
Nodes (10): GetOrLoad(), TransactionDetail, AccountNamedTx(), LedgerRepository, Service, NewService(), validateEntries(), accountNamed() (+2 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.08
Nodes (35): NewServer(), AccountType, payInstallments(), alike(), balanceBefore(), better(), categoryRules(), counterpart() (+27 more)

### Community 3 - ".OpenBills"
Cohesion: 0.27
Nodes (9): Bill, CardOwing, CardPayment, querier, AllocatePayments(), CurrentCycles(), SettleInstallmentsTx(), userBills() (+1 more)

### Community 4 - "CreateTransactionRequest"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, CreateTransactionResponse, RecordCreditCardTransactionRequest, RecordCreditCardTransactionResponse

### Community 5 - "testing.T"
Cohesion: 0.08
Nodes (70): fixture, TestRecordCreditCardTransactionRequiresPurchaseDate(), date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext() (+62 more)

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

### Community 9 - "main.go"
Cohesion: 0.11
Nodes (23): getEnv(), getEnvInt(), NewRedis(), validateCardRules(), TestCheckEdit(), checkEdit(), entry(), TestValidateEntries() (+15 more)

### Community 10 - "TransactionResponse"
Cohesion: 0.06
Nodes (4): GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 11 - "InvalidateCreditCard"
Cohesion: 0.13
Nodes (17): book(), booked(), dayStart(), ensureAccount(), entries(), Service, last4(), loanDues() (+9 more)

### Community 12 - "github.com/shopspring/decimal.Decimal"
Cohesion: 0.12
Nodes (28): Paikot, PaikotLink, UpsertBillTx(), asked(), Charges(), covered(), Left(), NextDue() (+20 more)

### Community 13 - "TransactionEntry"
Cohesion: 0.07
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (4): TransactionController, CreateTransactionRequestDto, TransactionMapper, TransactionService

### Community 15 - "github.com/google/uuid.UUID"
Cohesion: 0.17
Nodes (14): CreditCardPaymentRequest, accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey(), UserCreditCardsKey() (+6 more)

### Community 16 - "main"
Cohesion: 0.12
Nodes (16): CardRepository, EntryRepository, loadEnvFromRepoRoot(), main(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), NewCardRepository() (+8 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (9): UserController, CreateInstallmentsRequestDto, Installment, LoanDetailsDto, MoneyFlowDto, Link, Paikot, PayableDto (+1 more)

### Community 18 - "PayablesCard.svelte"
Cohesion: 0.05
Nodes (47): active, picked, { slides }, { tile, large = false }, cardPlans, dueNextMonth, dues, forecastPositions (+39 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "LedgerEntry"
Cohesion: 0.07
Nodes (4): file_finance_proto_rawDescGZIP(), GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 22 - "UserController.java"
Cohesion: 0.14
Nodes (6): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountService, LedgerEntryService

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 25 - "finance.pb.go"
Cohesion: 0.10
Nodes (3): file_finance_proto_init(), init(), Entry

### Community 26 - "finance_grpc.pb.go"
Cohesion: 0.13
Nodes (5): _FinanceEngine_GetAccountSummary_Handler(), _FinanceEngine_GetPayables_Handler(), _FinanceEngine_GetUserNetWorth_Handler(), _FinanceEngine_HealthCheck_Handler(), UnsafeFinanceEngineServer

### Community 27 - "User Transactions RPC"
Cohesion: 0.22
Nodes (3): Line, BankStatementParserTest, StatementXlsxTextTest

### Community 28 - "GetCreditCardStatementResponse"
Cohesion: 0.06
Nodes (3): GetCreditCardStatementRequest, GetCreditCardStatementResponse, AccountType

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.11
Nodes (25): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, svelte-chartjs@^4.0.1 (+17 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.12
Nodes (16): add(), bank, canImport, { data, form }, dragging, fileError, fileInput, files (+8 more)

### Community 31 - "currency.ts"
Cohesion: 0.07
Nodes (26): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, area (+18 more)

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
Cohesion: 0.08
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "UnimplementedFinanceEngineServer"
Cohesion: 0.13
Nodes (7): _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetUserTotalCredit_Handler(), _FinanceEngine_ListBankStatements_Handler(), _FinanceEngine_UpdateCreditCard_Handler(), UnimplementedFinanceEngineServer, RegisterFinanceEngineServer()

### Community 43 - "api/accounts.ts"
Cohesion: 0.08
Nodes (44): @sveltejs/kit@^2.63.0, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), getUserAccounts() (+36 more)

### Community 44 - "bigdecimal"
Cohesion: 0.06
Nodes (3): DateFormat, Result, MariScreenshotParserTest

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 46 - "StatementRepository"
Cohesion: 0.27
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 47 - "transactions/+page.svelte"
Cohesion: 0.06
Nodes (30): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+22 more)

### Community 48 - "Server"
Cohesion: 0.08
Nodes (14): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), TestClampLimit(), TestToStatus(), TestToStatusHidesUnexpectedErrors() (+6 more)

### Community 49 - "google.golang.org/grpc.UnaryServerInterceptor"
Cohesion: 0.14
Nodes (7): _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_GetMoneyFlows_Handler(), _FinanceEngine_GetRecentTransactions_Handler(), _FinanceEngine_GetTransaction_Handler(), _FinanceEngine_GetUserAccounts_Handler(), _FinanceEngine_PayInstallment_Handler(), _FinanceEngine_SetPaikotLink_Handler()

### Community 50 - "Bank"
Cohesion: 0.13
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 51 - "CreditCard"
Cohesion: 0.14
Nodes (14): BillingCycle, CreditCard, CreditCardTransactionRequest, CreditCardKey(), CalculateBillingCycle(), CalculateDueDate(), CalculateStartDate(), CalculateStatementDate() (+6 more)

### Community 52 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.05
Nodes (4): ImportLoanRequest, UpdateInstallmentsRequest, UpdateInstallmentsResponse, Installment

### Community 54 - "ScheduleRepository"
Cohesion: 0.12
Nodes (9): collectOccurrences(), Payable, scanOccurrence(), scanSchedule(), Service, NewService(), ScheduledTransaction, ScheduledTransactionOccurrence (+1 more)

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.31
Nodes (11): getRecentTransactions(), getUserFinancialSummary(), actions, lastMonths(), lastWeeks(), load(), loadFlowHistory(), loadNetWorthHistory() (+3 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.05
Nodes (34): amount, busy, close(), closed(), detail, dialog, docked, editing (+26 more)

### Community 60 - "transactions/[id]/+page.svelte"
Cohesion: 0.15
Nodes (7): { title, description, children }, balanced, currency, { data, form }, editing, totalCredit, totalDebit

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.23
Nodes (6): Amount, BankStatementParser, CardSummary, Dated, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.10
Nodes (30): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+22 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 69 - "ClearUserTransactionsRequest"
Cohesion: 0.12
Nodes (3): _FinanceEngine_ClearUserTransactions_Handler(), ClearUserTransactionsRequest, ClearUserTransactionsResponse

### Community 70 - "svelte"
Cohesion: 0.33
Nodes (5): svelte@^5.56.1, account, loading, AccountDto, svelte

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.07
Nodes (3): LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (16): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+8 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 78 - "UserService.java"
Cohesion: 0.17
Nodes (5): CreditCardTermsDto, RecentTransactionDto, TransactionDto, TransactionPageDto, AccountMapper

### Community 79 - "Go Module"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 81 - "com.finankal:finankal"
Cohesion: 0.38
Nodes (3): dev.sh script, start(), t()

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
Cohesion: 0.06
Nodes (11): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto (+3 more)

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.19
Nodes (7): Flow, { history = [], spending = [], gains = [], weeklyGains = [] }, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth(), SCENARIOS

### Community 103 - "StatementImportController.java"
Cohesion: 0.13
Nodes (11): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed (+3 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "FinanceEngineServer"
Cohesion: 0.08
Nodes (6): NewFinanceEngineClient(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer

### Community 131 - "MariScreenshotParser"
Cohesion: 0.50
Nodes (3): Key, MariScreenshotParser, Partial

### Community 136 - "DeleteTransactionRequest"
Cohesion: 0.09
Nodes (3): DeleteTransactionRequest, DeleteTransactionResponse, ImportLoanResponse

### Community 167 - "BankStatementSummary"
Cohesion: 0.07
Nodes (3): ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

## Knowledge Gaps
- **25 isolated node(s):** `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO`, `BPI` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 945 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **45 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Payable` connect `Pay Statement RPC` to `DeleteTransactionRequest`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `finance.pb.go`, `GetPayablesResponse`, `finance.pb.go`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **What connects `ALREADY_IMPORTED`, `FAILED`, `IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `accounts/[id]/+page.svelte` be split into smaller, more focused modules?**
  _Cohesion score 0.07661290322580645 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementRequest` connect `ImportBankStatementRequest` to `DeleteTransactionRequest`, `.ImportBankStatement`, `FinanceEngineServer`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `finance.pb.go`, `finance.pb.go`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.08870056497175141 - nodes in this community are weakly interconnected._
- **Why does `file_finance_proto_rawDescGZIP()` connect `LedgerEntry` to `CreateTransactionRequest`, `Account`, `DeleteTransactionRequest`, `TransactionResponse`, `TransactionEntry`, `Pay Statement RPC`, `GetPayablesResponse`, `finance.pb.go`, `GetCreditCardStatementResponse`, `CreateCreditCardRequest`, `Installment`, `ImportBankStatementRequest`, `SetPaikotLinkRequest`, `BankStatementSummary`, `GetMoneyFlowsRequest`, `UpdateCreditCardRequest`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `GetLoanRequest`, `ClearUserTransactionsRequest`, `RecentTransaction`, `finance.GetRecentTransactionsRequest`, `file_finance_proto_rawDescGZIP`, `PayInstallmentRequest`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `PayCreditCardStatementRequest`, `FinanceEngineServer`?**
  _High betweenness centrality (0.015) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.07619738751814223 - nodes in this community are weakly interconnected._