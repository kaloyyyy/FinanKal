# Graph Report - FinanKal  (2026-11-28)

## Corpus Check
- 198 files · ~120,254 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2682 nodes · 6559 edges · 176 communities (73 shown, 103 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 427 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f6062794`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Account
- LedgerRepository
- gRPC Client Interfaces
- testing.T
- TransactionEntry
- CreditCard
- Ledger Entries RPC
- Credit Statement RPC
- UserController.java
- main.go
- Entry
- time.Time
- finance_grpc.pb.go
- TransactionEntry
- Spring DTO Mappers
- MetricCard.svelte
- GlobalExceptionHandler.java
- Create Credit Card RPC
- PaikotCard.svelte
- Spring Transaction Requests
- LedgerEntry
- Pay Statement RPC
- AccountController.java
- billing_test.go
- Get Transaction RPC
- ImportLoanRequest
- User Transactions RPC
- GetCreditCardStatementResponse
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
- api/accounts.ts
- bigdecimal
- Credit Entry Repository
- finance.pb.go
- Spring Transaction Service
- Server
- RecordCreditCardTransactionResponse
- CreditCardTransactionRequest
- CreateTransactionResponse
- UpdateInstallmentsRequest
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- accounts/+page.svelte
- TransactionDrawer.svelte
- StatementXlsxText.java
- Spring Boot Entrypoint
- Dashboard Page Loader
- Bank
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- accounts/[id]/+page.svelte
- credit/service_integration_test.go
- GetUserTotalResponse
- SvelteKit App Types
- Kaloy SQL Script
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- finance.GetRecentTransactionsRequest
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- ForecastCharts.svelte
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- google.golang.org/protobuf/runtime/protoimpl.MessageState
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
- StatementImportController.java
- main
- transactions/+page.svelte
- .parse
- .OpenBills
- StatementImageText.java
- StatementRepository
- interest_test.go
- FinanceEngineClient
- NewRedis
- BankStatementSummary
- service_test.go
- fixture
- AccountsPanel.svelte
- go_pkg_testing
- PayablesCard.svelte
- entry
- financeEngineClient
- GetAccountSummaryRequest
- StatementImportController.java
- FinanceEngineServer
- CreateCreditCardResponse
- GetPayablesRequest
- GetTransactionRequest
- svelte
- PayCreditCardStatementResponse
- payInstallments

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 74 edges
2. `Server` - 41 edges
3. `FinanceEngineServer` - 36 edges
4. `toStatus()` - 36 edges
5. `FinanceEngineClient` - 35 edges
6. `financeEngineClient` - 35 edges
7. `parseID()` - 34 edges
8. `setup()` - 33 edges
9. `LedgerRepository` - 32 edges
10. `Payable` - 30 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `counterpart()` --calls--> `calendarDate()`  [INFERRED]
  engine-go/internal/statement/repository.go → engine-go/internal/statement/service.go
- `TestTakeExistingMatchesATransferThatIncludesTheFee()` --calls--> `takeExisting()`  [INFERRED]
  engine-go/internal/statement/take_existing_test.go → engine-go/internal/statement/service.go
- `InvalidateCreditCard()` --calls--> `CreditCardKey()`  [INFERRED]
  engine-go/internal/cache/invalidate.go → engine-go/internal/cache/keys.go
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (176 total, 103 thin omitted)

### Community 1 - "LedgerRepository"
Cohesion: 0.07
Nodes (21): GetOrLoad(), accountKeys(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey() (+13 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.07
Nodes (46): AccountType, TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), accountNamed(), alike(), alnum(), balanceBefore() (+38 more)

### Community 3 - "testing.T"
Cohesion: 0.14
Nodes (35): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), date(), money(), setup() (+27 more)

### Community 5 - "CreditCard"
Cohesion: 0.23
Nodes (4): CardOwing, CreditCard, CreditCardKey(), scanCard()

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

### Community 9 - "main.go"
Cohesion: 0.19
Nodes (4): validateCardRules(), last4(), kindName(), last4()

### Community 11 - "time.Time"
Cohesion: 0.09
Nodes (38): Paikot, PaikotLink, UpsertBillTx(), asked(), Charges(), covered(), Left(), NextDue() (+30 more)

### Community 12 - "finance_grpc.pb.go"
Cohesion: 0.08
Nodes (35): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+27 more)

### Community 13 - "TransactionEntry"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, GetUserTransactionsResponse, RecordCreditCardTransactionRequest, TransactionResponse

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

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.07
Nodes (4): UserController, LoanDetailsDto, Link, UserService

### Community 18 - "PaikotCard.svelte"
Cohesion: 0.07
Nodes (24): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+16 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 22 - "AccountController.java"
Cohesion: 0.13
Nodes (6): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountService, LedgerEntryService

### Community 23 - "billing_test.go"
Cohesion: 0.23
Nodes (17): CalculateBillingCycle(), CalculateDueDate(), CalculateStartDate(), CalculateStatementDate(), firstOfMonth(), isWeekend(), NextStatementDate(), StatementDateIn() (+9 more)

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

### Community 33 - "CreateInstallmentsRequest"
Cohesion: 0.09
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 35 - "ImportBankStatementRequest"
Cohesion: 0.06
Nodes (4): parseOptionalAmount(), ImportBankStatementRequest, ImportBankStatementResponse, StatementRow

### Community 36 - "devDependencies"
Cohesion: 0.08
Nodes (24): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+16 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.08
Nodes (4): parseDate(), GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 43 - "api/accounts.ts"
Cohesion: 0.08
Nodes (49): CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), getUserAccounts(), LoanDetails (+41 more)

### Community 44 - "bigdecimal"
Cohesion: 0.07
Nodes (9): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, MoneyFlowDto, Paikot, PayableDto, Key, MariScreenshotParser (+1 more)

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 46 - "finance.pb.go"
Cohesion: 0.06
Nodes (5): file_finance_proto_init(), GetBalanceResponse, GetLedgerEntriesRequest, GetUserAccountsRequest, init()

### Community 47 - "Spring Transaction Service"
Cohesion: 0.08
Nodes (4): file_finance_proto_rawDescGZIP(), DeleteTransactionRequest, DeleteTransactionResponse, GetCreditCardStatementRequest

### Community 48 - "Server"
Cohesion: 0.10
Nodes (8): parseAmount(), parseID(), toProtoTransaction(), toStatus(), GetUserTotalRequest, GetUserTransactionsRequest, LogPgError(), Server

### Community 50 - "CreditCardTransactionRequest"
Cohesion: 0.20
Nodes (4): BillingCycle, CreditCardPaymentRequest, CreditCardTransactionRequest, validateAmount()

### Community 53 - "google.golang.org/protobuf/runtime/protoimpl.UnknownFields"
Cohesion: 0.08
Nodes (4): ClearUserTransactionsRequest, GetBalanceRequest, HealthRequest, HealthResponse

### Community 54 - "ScheduleRepository"
Cohesion: 0.15
Nodes (8): collectOccurrences(), scanOccurrence(), scanSchedule(), Service, NewService(), ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 55 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.08
Nodes (4): ClearUserTransactionsResponse, DeleteInstallmentsRequest, DeleteInstallmentsResponse, UpdateLoanResponse

### Community 56 - "accounts/+page.svelte"
Cohesion: 0.13
Nodes (13): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, held, lists (+5 more)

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
Cohesion: 0.10
Nodes (25): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+17 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "accounts/[id]/+page.svelte"
Cohesion: 0.07
Nodes (34): badge, Icon, MONEY, { name, type }, tint, active, picked, { slides } (+26 more)

### Community 68 - "credit/service_integration_test.go"
Cohesion: 0.26
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "finance.GetRecentTransactionsRequest"
Cohesion: 0.08
Nodes (3): GetRecentTransactionsRequest, GetRecentTransactionsResponse, UpdateTransactionResponse

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.07
Nodes (3): GetLoanRequest, LoanDetails, UpdateLoanRequest

### Community 76 - "Statements API Stub"
Cohesion: 0.13
Nodes (14): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+6 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 78 - "ForecastCharts.svelte"
Cohesion: 0.21
Nodes (6): { history = [], spending = [] }, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth(), SCENARIOS

### Community 79 - "Go Module"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 81 - "com.finankal:finankal"
Cohesion: 0.38
Nodes (3): dev.sh script, start(), t()

### Community 82 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.08
Nodes (4): DeleteLoanRequest, DeleteLoanResponse, GetPayablesResponse, ListBankStatementsRequest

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

### Community 103 - "StatementImportController.java"
Cohesion: 0.17
Nodes (10): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, Screenshot (+2 more)

### Community 107 - "main"
Cohesion: 0.10
Nodes (18): CardRepository, EntryRepository, loadEnvFromRepoRoot(), main(), NewServer(), NewCardRepository(), NewEntryRepository(), Service (+10 more)

### Community 108 - "transactions/+page.svelte"
Cohesion: 0.15
Nodes (14): accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days, describe() (+6 more)

### Community 110 - ".parse"
Cohesion: 0.38
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - ".OpenBills"
Cohesion: 0.33
Nodes (8): Bill, CardPayment, querier, Service, AllocatePayments(), SettleInstallmentsTx(), userBills(), userCardPayments()

### Community 117 - "StatementRepository"
Cohesion: 0.27
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 118 - "interest_test.go"
Cohesion: 0.44
Nodes (9): amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday(), TestLeftWithoutInterestAndOnSchedule() (+1 more)

### Community 120 - "NewRedis"
Cohesion: 0.50
Nodes (3): getEnv(), getEnvInt(), NewRedis()

### Community 131 - "service_test.go"
Cohesion: 0.29
Nodes (10): Principal(), datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules() (+2 more)

### Community 133 - "AccountsPanel.svelte"
Cohesion: 0.15
Nodes (13): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, Account (+5 more)

### Community 135 - "PayablesCard.svelte"
Cohesion: 0.08
Nodes (30): cardPlans, dueNextMonth, dues, forecastPositions, month(), nextInstallments, planDues(), plansReady (+22 more)

### Community 149 - "svelte"
Cohesion: 0.33
Nodes (5): svelte@^5.56.1, account, loading, AccountDto, svelte

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 886 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **103 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TransactionResponse` connect `TransactionEntry` to `finance.pb.go`, `Server`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Account` be split into smaller, more focused modules?**
  _Cohesion score 0.09523809523809523 - nodes in this community are weakly interconnected._
- **Why does `Payable` connect `Pay Statement RPC` to `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `LedgerRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.07343987823439878 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementResponse` connect `ImportBankStatementRequest` to `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.07115384615384615 - nodes in this community are weakly interconnected._