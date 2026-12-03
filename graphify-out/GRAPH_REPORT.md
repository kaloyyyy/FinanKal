# Graph Report - FinanKal  (2026-12-03)

## Corpus Check
- 200 files · ~124,881 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2650 nodes · 6216 edges · 158 communities (70 shown, 88 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 212 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9f7a5f13`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NetWorthChart.svelte
- context.Context
- credit/service_integration_test.go
- bigdecimal
- AccountDeadlines.svelte
- accounts/+page.svelte
- Ledger Entries RPC
- new/+page.svelte
- Account
- main.go
- ImportLoanResponse
- Bank
- InvalidateCreditCard
- TransactionEntry
- Spring DTO Mappers
- main
- BankStatementSummary
- Create Credit Card RPC
- GetUserTotalRequest
- Spring Transaction Requests
- LedgerEntry
- Pay Statement RPC
- StatementImportService.java
- StatementXlsxTextTest.java
- Get Transaction RPC
- GetPayablesRequest
- finance_grpc.pb.go
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- ListBankStatementsRequest
- CreateCreditCardRequest
- StatementXlsxText
- StatementCsvText
- ImportBankStatementRequest
- devDependencies
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- MoneyFlow
- statement/repository.go
- UpdateCreditCardRequest
- GetAccountSummaryResponse
- api/accounts.ts
- Credit Entry Repository
- StatementRepository
- accounts/[id]/+page.svelte
- Server
- time.Time
- billing_test.go
- ImportLoanRequest
- Entry
- ScheduleRepository
- finance.pb.go
- routes/+page.server.ts
- TransactionEditForm.svelte
- GetLedgerEntriesRequest
- ClearUserTransactionsRequest
- DeleteInstallmentsRequest
- Spring Boot Entrypoint
- Dashboard Page Loader
- transactions/+page.svelte
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- testing.T
- .OpenBills
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- SvelteKit App Types
- Kaloy SQL Script
- RecentTransaction
- finance.pb.go
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- AccountType
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- interest_test.go
- MainApplication.java
- grpc
- grpc
- finankal-ui SvelteKit Project
- transaction.ts
- prettier.config.js
- app.d.ts
- CreateInstallmentsResponse
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- service_test.go
- google.golang.org/protobuf/reflect/protoreflect.Message
- ForecastCharts.svelte
- StatementImportController.java
- RecordCreditCardTransactionResponse
- UnimplementedFinanceEngineServer
- google.golang.org/grpc.UnaryServerInterceptor
- PayCreditCardStatementRequest
- PayablesCard.svelte
- MayaScreenshotParserTest.java
- context.Context
- checkEdit
- statement/repository.go
- ImportBankStatementResponse
- entry
- RegisterFinanceEngineServer
- _FinanceEngine_CreateCreditCard_Handler
- GetUserTotalResponse
- file_finance_proto_rawDescGZIP
- GetUserTransactionsRequest
- DeleteLoanRequest
- GetRecentTransactionsResponse
- _FinanceEngine_CreateInstallments_Handler
- MariScreenshotParser
- CreateCreditCardResponse
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- GetBalanceRequest
- GetCreditCardStatementRequest
- DeleteTransactionRequest
- _FinanceEngine_CreateTransaction_Handler
- _FinanceEngine_DeleteInstallments_Handler
- _FinanceEngine_GetAccountSummary_Handler
- PayCreditCardStatementResponse
- _FinanceEngine_GetLoan_Handler
- _FinanceEngine_GetMoneyFlows_Handler
- _FinanceEngine_GetPayables_Handler
- _FinanceEngine_GetTransaction_Handler
- _FinanceEngine_GetUserAccounts_Handler
- migrate_to_cloud.sh
- _FinanceEngine_GetUserTotalCredit_Handler
- _FinanceEngine_GetUserTotalDebit_Handler
- _FinanceEngine_ImportBankStatement_Handler
- _FinanceEngine_ImportLoan_Handler
- _FinanceEngine_ListBankStatements_Handler
- _FinanceEngine_PayInstallment_Handler
- _FinanceEngine_UpdateCreditCard_Handler
- _FinanceEngine_UpdateInstallments_Handler
- _FinanceEngine_UpdateLoan_Handler
- _FinanceEngine_UpdateTransaction_Handler
- @sveltejs/vite-plugin-svelte@^7.1.2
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
9. `setup()` - 35 edges
10. `parseID()` - 34 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go
- `billedInstallments()` --calls--> `calendarDate()`  [INFERRED]
  engine-go/internal/statement/installments.go → engine-go/internal/statement/service.go
- `counterpart()` --calls--> `calendarDate()`  [INFERRED]
  engine-go/internal/statement/repository.go → engine-go/internal/statement/service.go
- `main()` --calls--> `NewServer()`  [INFERRED]
  engine-go/cmd/server/main.go → engine-go/cmd/server/server.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (158 total, 88 thin omitted)

### Community 0 - "NetWorthChart.svelte"
Cohesion: 0.10
Nodes (17): area, compact, coords, { daily = [], weekly = [], monthly = [] }, line, period, PERIODS, Point (+9 more)

### Community 1 - "context.Context"
Cohesion: 0.07
Nodes (21): GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey(), UserCreditCardsKey() (+13 more)

### Community 2 - "credit/service_integration_test.go"
Cohesion: 0.30
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 3 - "bigdecimal"
Cohesion: 0.14
Nodes (5): CreateInstallmentsRequestDto, Installment, LoanDetailsDto, MoneyFlowDto, RecentTransactionDto

### Community 4 - "AccountDeadlines.svelte"
Cohesion: 0.10
Nodes (12): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, billed = [], isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+4 more)

### Community 5 - "accounts/+page.svelte"
Cohesion: 0.07
Nodes (26): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, Account (+18 more)

### Community 6 - "Ledger Entries RPC"
Cohesion: 0.05
Nodes (40): build, container_name, depends_on, environment, ports, restart, context, dockerfile (+32 more)

### Community 7 - "new/+page.svelte"
Cohesion: 0.05
Nodes (32): {
        canSubmit,
        loading = false,
        onCancel
    }, Props, Account, {
        accounts,
        entries = $bindable()
    }, creditCount, debitCount, Entry, Props (+24 more)

### Community 9 - "main.go"
Cohesion: 0.20
Nodes (4): validateCardRules(), last4(), kindName(), last4()

### Community 11 - "Bank"
Cohesion: 0.15
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 12 - "InvalidateCreditCard"
Cohesion: 0.11
Nodes (11): CardRepository, CreditCard, CreditCardPaymentRequest, deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), CreditCardKey(), scanCard() (+3 more)

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.11
Nodes (6): TransactionController, CreateTransactionEntryDto, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "main"
Cohesion: 0.16
Nodes (14): EntryRepository, loadEnvFromRepoRoot(), main(), getEnv(), getEnvInt(), NewRedis(), NewCardRepository(), NewEntryRepository() (+6 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.06
Nodes (7): GlobalExceptionHandler, UserController, CreditCardTermsDto, Link, Paikot, PayableDto, UserService

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 22 - "StatementImportService.java"
Cohesion: 0.08
Nodes (7): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountMapper, AccountService, LedgerEntryService

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 26 - "finance_grpc.pb.go"
Cohesion: 0.15
Nodes (4): _FinanceEngine_GetBalance_Handler(), _FinanceEngine_GetUserNetWorth_Handler(), _FinanceEngine_PayCreditCardStatement_Handler(), UnsafeFinanceEngineServer

### Community 27 - "User Transactions RPC"
Cohesion: 0.22
Nodes (3): Line, BankStatementParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.11
Nodes (25): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, svelte-chartjs@^4.0.1 (+17 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.12
Nodes (16): add(), bank, canImport, { data, form }, dragging, fileError, fileInput, files (+8 more)

### Community 36 - "devDependencies"
Cohesion: 0.10
Nodes (21): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1, @tailwindcss/forms@^0.5.11 (+13 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 40 - "statement/repository.go"
Cohesion: 0.07
Nodes (39): NewServer(), AccountType, billedInstallments(), dateCardPlans(), payInstallments(), TestBilledInstallments(), accountNamed(), alike() (+31 more)

### Community 43 - "api/accounts.ts"
Cohesion: 0.08
Nodes (45): @sveltejs/kit@^2.63.0, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails (+37 more)

### Community 45 - "Credit Entry Repository"
Cohesion: 0.16
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, ChecklistCell (+8 more)

### Community 46 - "StatementRepository"
Cohesion: 0.19
Nodes (5): BillingCycle, CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 47 - "accounts/[id]/+page.svelte"
Cohesion: 0.05
Nodes (40): lucide-svelte@^1.0.1, badge, Icon, MONEY, { name, type }, tint, lines, {
        transactions = []
    } (+32 more)

### Community 48 - "Server"
Cohesion: 0.14
Nodes (9): clampLimit(), parseAmount(), parseDate(), parseID(), parseOptionalAmount(), toProtoTransaction(), toStatus(), LogPgError() (+1 more)

### Community 49 - "time.Time"
Cohesion: 0.08
Nodes (43): CardPayment, CreditCardTransactionRequest, Paikot, PaikotLink, UpsertBillTx(), asked(), covered(), Left() (+35 more)

### Community 50 - "billing_test.go"
Cohesion: 0.23
Nodes (17): CalculateBillingCycle(), CalculateDueDate(), CalculateStartDate(), CalculateStatementDate(), firstOfMonth(), isWeekend(), NextStatementDate(), StatementDateIn() (+9 more)

### Community 52 - "ImportLoanRequest"
Cohesion: 0.04
Nodes (4): CreateInstallmentsRequest, ImportLoanRequest, Installment, UpdateInstallmentsRequest

### Community 54 - "ScheduleRepository"
Cohesion: 0.13
Nodes (8): collectOccurrences(), scanOccurrence(), scanSchedule(), Service, NewService(), ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 55 - "finance.pb.go"
Cohesion: 0.08
Nodes (4): GetLoanRequest, HealthResponse, UpdateInstallmentsResponse, UpdateLoanResponse

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.31
Nodes (15): getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), formatDate(), formatMonth(), actions, dayOf(), lastDays() (+7 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.05
Nodes (34): amount, busy, close(), closed(), detail, dialog, docked, editing (+26 more)

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.18
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "transactions/+page.svelte"
Cohesion: 0.15
Nodes (14): accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days, describe() (+6 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.20
Nodes (15): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+7 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "testing.T"
Cohesion: 0.10
Nodes (37): TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), date(), money(), setup(), TestAccountIsFoundByNumberOrCreated() (+29 more)

### Community 68 - ".OpenBills"
Cohesion: 0.27
Nodes (7): Bill, CardOwing, querier, AllocatePayments(), SettleInstallmentsTx(), userBills(), userCardPayments()

### Community 69 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.08
Nodes (4): ClearUserTransactionsResponse, GetTransactionRequest, HealthRequest, PayInstallmentResponse

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "finance.pb.go"
Cohesion: 0.08
Nodes (4): file_finance_proto_init(), init(), GetRecentTransactionsRequest, UpdateCreditCardResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (16): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+8 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 79 - "Go Module"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 81 - "com.finankal:finankal"
Cohesion: 0.38
Nodes (3): dev.sh script, start(), t()

### Community 82 - "interest_test.go"
Cohesion: 0.41
Nodes (11): Charges(), amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday() (+3 more)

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
Nodes (11): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto (+3 more)

### Community 98 - "service_test.go"
Cohesion: 0.29
Nodes (10): Principal(), datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules() (+2 more)

### Community 99 - "google.golang.org/protobuf/reflect/protoreflect.Message"
Cohesion: 0.08
Nodes (3): CreateTransactionResponse, GetBalanceResponse, GetUserAccountsRequest

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.10
Nodes (15): svelte@^5.56.1, Flow, { history = [], gains = [], weeklyGains = [], dailyGains = [] }, period, PERIODS, Point, { title, description, children }, account (+7 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.12
Nodes (11): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed (+3 more)

### Community 105 - "UnimplementedFinanceEngineServer"
Cohesion: 0.17
Nodes (6): _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_GetCreditCardStatement_Handler(), _FinanceEngine_GetLedgerEntries_Handler(), _FinanceEngine_RecordCreditCardTransaction_Handler(), _FinanceEngine_SetPaikotLink_Handler(), UnimplementedFinanceEngineServer

### Community 106 - "google.golang.org/grpc.UnaryServerInterceptor"
Cohesion: 0.18
Nodes (5): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetRecentTransactions_Handler(), _FinanceEngine_GetUserTransactions_Handler(), _FinanceEngine_HealthCheck_Handler()

### Community 109 - "PayablesCard.svelte"
Cohesion: 0.06
Nodes (45): active, picked, { slides }, largest, sides, {
        tile,
        slices = {}
    }, { tile, large = false }, cards (+37 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "context.Context"
Cohesion: 0.04
Nodes (4): NewFinanceEngineClient(), FinanceEngineClient, financeEngineClient, FinanceEngineServer

### Community 120 - "statement/repository.go"
Cohesion: 0.11
Nodes (13): TestMatchInstallments(), TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), alnum(), categoryFor(), learnedKey(), mentions() (+5 more)

### Community 126 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (4): file_finance_proto_rawDescGZIP(), DeleteLoanResponse, DeleteTransactionResponse, GetMoneyFlowsRequest

### Community 131 - "MariScreenshotParser"
Cohesion: 0.36
Nodes (4): Key, MariScreenshotParser, Partial, MariScreenshotParserTest

### Community 133 - "google.golang.org/protobuf/runtime/protoimpl.UnknownFields"
Cohesion: 0.08
Nodes (4): DeleteInstallmentsResponse, GetAccountSummaryRequest, SetPaikotLinkResponse, UpdateTransactionResponse

### Community 167 - "BankStatementSummary"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, GetUserTransactionsResponse, RecordCreditCardTransactionRequest, TransactionResponse

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 968 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **88 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `payInstallments()` connect `statement/repository.go` to `context.Context`, `main.go`, `context.Context`, `time.Time`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `NetWorthChart.svelte` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `dateCardPlans()` connect `statement/repository.go` to `context.Context`, `main.go`, `context.Context`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.0687719298245614 - nodes in this community are weakly interconnected._
- **Why does `counterpart()` connect `statement/repository.go` to `statement/repository.go`, `time.Time`, `context.Context`, `context.Context`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Should `bigdecimal` be split into smaller, more focused modules?**
  _Cohesion score 0.1437908496732026 - nodes in this community are weakly interconnected._