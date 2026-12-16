# Graph Report - FinanKal  (2026-12-14)

## Corpus Check
- 234 files · ~149,962 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .example 2, .iml 2)

## Summary
- 3070 nodes · 7878 edges · 139 communities (76 shown, 63 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 503 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `16159d11`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- CreateTransactionRequest
- context.Context
- users/service_integration_test.go
- TransactionResponse
- AccountDeadlines.svelte
- accounts/+page.svelte
- Ledger Entries RPC
- new/+page.svelte
- BankStatementParser
- main.go
- ImportLoanRequest
- ImportBankStatementRequest
- StatementRepository
- TransactionEntry
- Spring DTO Mappers
- Server
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- Create Credit Card RPC
- oidc.ts
- Spring Transaction Requests
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- Pay Statement RPC
- UserService.java
- ApiSecurityTest.java
- Get Transaction RPC
- uuid
- context.Context
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- main.go
- CreateCreditCardRequest
- StatementXlsxText
- StatementCsvText
- ImportBankStatementResponse
- devDependencies
- toStatus
- InstallmentDialog.svelte
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- statement/repository.go
- api
- GetAccountSummaryRequest
- PayablesCard.svelte
- bigdecimal
- statementChecklist.ts
- Bill
- transactions/[id]/+page.svelte
- PageHeader.svelte
- time.Time
- GetProfileRequest
- ResolveUserRequest
- CreateInstallmentsRequest
- ScheduleRepository
- GetLoanRequest
- routes/+page.server.ts
- TransactionEditForm.svelte
- billing_test.go
- ClearUserTransactionsRequest
- DeleteInstallmentsRequest
- .listStatements
- Dashboard Page Loader
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- testing.T
- ExportUserDataRequest
- google.golang.org/protobuf/reflect/protoreflect.Message
- DeleteUserRequest
- spring
- SecurityConfig.java
- file_finance_proto_rawDescGZIP
- GetRecentTransactionsRequest
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- AccountType
- Service
- PayInstallmentRequest
- com.finankal:finankal
- interest_test.go
- MainApplication.java
- grpc
- springdoc
- finankal-ui SvelteKit Project
- transaction.ts
- prettier.config.js
- app.d.ts
- ApiSecurityTest
- lombok.Data
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- service_test.go
- ForecastCharts.svelte
- credit/service_integration_test.go
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- StatementImportController.java
- RecordCreditCardTransactionRequest
- NetWorthChart.svelte
- PayCreditCardStatementRequest
- MayaScreenshotParserTest.java
- UnimplementedFinanceEngineServer
- MovableClock
- Claims
- checkEdit
- dateCardPlans
- entry
- DeleteLoanRequest
- MariScreenshotParser
- GetBalanceRequest
- DeleteTransactionRequest
- vite.config.ts
- file_finance_proto_rawDescGZIP
- migrate_to_cloud.sh
- UpdateInstallmentsRequest

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 84 edges
2. `Server` - 50 edges
3. `UnimplementedFinanceEngineServer` - 42 edges
4. `Line` - 41 edges
5. `FinanceEngineServer` - 41 edges
6. `toStatus()` - 41 edges
7. `FinanceEngineClient` - 40 edges
8. `financeEngineClient` - 40 edges
9. `parseID()` - 38 edges
10. `setup()` - 36 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestAppRoleNormalUse()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/app_role_integration_test.go → engine-go/internal/statement/repository.go
- `seedUser()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/ownership_integration_test.go → engine-go/internal/statement/repository.go
- `Seed()` --calls--> `account`  [INFERRED]
  engine-go/internal/testdb/testdb.go → engine-go/internal/statement/repository.go
- `counterpart()` --calls--> `calendarDate()`  [INFERRED]
  engine-go/internal/statement/repository.go → engine-go/internal/statement/service.go

## Import Cycles
- 2-file cycle: `engine-go/internal/db/rls_integration_test.go -> engine-go/internal/testdb/testdb.go -> engine-go/internal/db/rls_integration_test.go`

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (139 total, 63 thin omitted)

### Community 1 - "context.Context"
Cohesion: 0.05
Nodes (27): fixture, GetOrLoad(), accountKeys(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), userKeys(), AccountBalanceKey() (+19 more)

### Community 2 - "users/service_integration_test.go"
Cohesion: 0.12
Nodes (22): userKey, CheckNoRLSBypass(), PoolConfig(), WithUser(), count(), TestBypassRoleRefused(), TestConnectionForgetsUser(), TestEveryTableHasForcedRLS() (+14 more)

### Community 3 - "TransactionResponse"
Cohesion: 0.07
Nodes (5): toProtoTransaction(), GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 4 - "AccountDeadlines.svelte"
Cohesion: 0.06
Nodes (31): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, billed = [], isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+23 more)

### Community 5 - "accounts/+page.svelte"
Cohesion: 0.04
Nodes (53): badge, Icon, MONEY, { name, type }, tint, { accounts, current }, groups, colors (+45 more)

### Community 6 - "Ledger Entries RPC"
Cohesion: 0.05
Nodes (41): build, container_name, depends_on, environment, ports, restart, context, dockerfile (+33 more)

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

### Community 8 - "BankStatementParser"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 9 - "main.go"
Cohesion: 0.24
Nodes (5): validateCardRules(), last4(), kindName(), last4(), Profile

### Community 10 - "ImportLoanRequest"
Cohesion: 0.06
Nodes (4): ImportLoanRequest, ImportLoanResponse, UpdateCreditCardRequest, UpdateCreditCardResponse

### Community 11 - "ImportBankStatementRequest"
Cohesion: 0.15
Nodes (3): parseAmount(), parseOptionalAmount(), ImportBankStatementRequest

### Community 12 - "StatementRepository"
Cohesion: 0.21
Nodes (5): BillingCycle, CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 13 - "TransactionEntry"
Cohesion: 0.08
Nodes (4): parseID(), UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (6): TransactionController, CreateTransactionEntryDto, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "Server"
Cohesion: 0.13
Nodes (24): TestAppRoleNormalUse(), main(), newTestServer(), seedRPCs(), seedUser(), serverOn(), sha(), snapshot() (+16 more)

### Community 16 - "google.golang.org/protobuf/runtime/protoimpl.UnknownFields"
Cohesion: 0.04
Nodes (5): GetUserAccountsResponse, ListBankStatementsRequest, ListBankStatementsResponse, Account, BankStatementSummary

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.05
Nodes (8): GlobalExceptionHandler, StatementNameRequest, UserController, Link, Paikot, PayableDto, ProfileDto, UserService

### Community 18 - "oidc.ts"
Cohesion: 0.12
Nodes (29): vitest@^5.1.2, handle(), authSecret(), completeLogin(), loginRedirect(), logoutUrl(), oidc(), originFor() (+21 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.07
Nodes (4): GetLedgerEntriesRequest, GetLedgerEntriesResponse, GetUserAccountsRequest, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.05
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "UserService.java"
Cohesion: 0.08
Nodes (9): AccountController, CreditCardController, LedgerEntryController, AccountDto, LedgerEntryDto, UserFilter, AccountService, CreditCardService (+1 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 25 - "uuid"
Cohesion: 0.10
Nodes (5): RecentTransactionDto, AccountMapper, Auth0Admin, Entry, UserDirectory

### Community 26 - "context.Context"
Cohesion: 0.09
Nodes (39): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_DeleteUser_Handler() (+31 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.17
Nodes (3): Line, BankStatementParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.09
Nodes (29): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, jose@^6.2.19 (+21 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.12
Nodes (16): add(), bank, canImport, { data, form }, dragging, fileError, fileInput, files (+8 more)

### Community 31 - "main.go"
Cohesion: 0.12
Nodes (6): TestUserInterceptor(), loadEnvFromRepoRoot(), userInterceptor(), getEnv(), getEnvInt(), NewRedis()

### Community 36 - "devDependencies"
Cohesion: 0.08
Nodes (24): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+16 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.10
Nodes (4): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow, Server

### Community 40 - "statement/repository.go"
Cohesion: 0.06
Nodes (52): AccountType, TestLearnedCategoryNeedsAClearMajority(), accountNamed(), alike(), alnum(), balanceBefore(), better(), categoryFor() (+44 more)

### Community 41 - "api"
Cohesion: 0.06
Nodes (58): CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails, updateCreditCard() (+50 more)

### Community 43 - "PayablesCard.svelte"
Cohesion: 0.09
Nodes (29): cardPlans, dueNextMonth, dues, forecastPositions, month(), nextInstallments, planDues(), plansKey (+21 more)

### Community 44 - "bigdecimal"
Cohesion: 0.06
Nodes (6): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, Result

### Community 45 - "statementChecklist.ts"
Cohesion: 0.32
Nodes (7): ChecklistCell, ChecklistRow, Coverage, day(), monthKey(), statementChecklist(), StatementPeriod

### Community 46 - "Bill"
Cohesion: 0.23
Nodes (8): Bill, CardPayment, querier, AllocatePayments(), SettleInstallmentsTx(), UpsertBillTx(), userBills(), userCardPayments()

### Community 47 - "transactions/[id]/+page.svelte"
Cohesion: 0.17
Nodes (8): lucide-svelte@^1.0.1, balanced, currency, { data, form }, editing, totalCredit, totalDebit, lucide-svelte

### Community 48 - "PageHeader.svelte"
Cohesion: 0.22
Nodes (6): svelte@^5.56.1, { title, description, children }, account, loading, AccountDto, svelte

### Community 49 - "time.Time"
Cohesion: 0.06
Nodes (49): CardOwing, CreditCard, CreditCardPaymentRequest, CreditCardTransactionRequest, Paikot, PaikotLink, NewServer(), CalculateBillingCycle() (+41 more)

### Community 52 - "CreateInstallmentsRequest"
Cohesion: 0.09
Nodes (3): CreateInstallmentsRequest, CreateInstallmentsResponse, Installment

### Community 54 - "ScheduleRepository"
Cohesion: 0.09
Nodes (9): collectOccurrences(), scanOccurrence(), scanSchedule(), Service, NewService(), validateInstallments(), ScheduledTransaction, ScheduledTransactionOccurrence (+1 more)

### Community 55 - "GetLoanRequest"
Cohesion: 0.17
Nodes (5): TestToStatus(), TestToStatusHidesUnexpectedErrors(), toStatus(), GetLoanRequest, LogPgError()

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.16
Nodes (24): cards, cents(), debts, links, months, {
        paikot,
        plain,
        paikotNow,
        plainNow,
        month,
        moves,
        accounts,
        error = ""
    }, payWindow(), soon (+16 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.05
Nodes (34): amount, busy, close(), closed(), detail, dialog, docked, editing (+26 more)

### Community 58 - "billing_test.go"
Cohesion: 0.46
Nodes (7): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestPaikotRoll(), TestStatementDateMovesOffWeekends()

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.09
Nodes (31): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+23 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "testing.T"
Cohesion: 0.12
Nodes (40): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), date(), money(), setup() (+32 more)

### Community 71 - "spring"
Cohesion: 0.06
Nodes (30): enabled, name, auth0, domain, management, port, finankal, rate-limit (+22 more)

### Community 72 - "SecurityConfig.java"
Cohesion: 0.09
Nodes (6): GrpcClientConfig, SecurityConfig, RateLimiter, Window, MutableClock, RateLimiterTest

### Community 73 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.07
Nodes (3): file_finance_proto_rawDescGZIP(), Entry, RecentTransaction

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (4): parseDate(), LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (17): columnOf(), COLUMNS, Flow, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode (+9 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.20
Nodes (10): scripts, build, check, check:watch, dev, format, lint, prepare (+2 more)

### Community 79 - "Service"
Cohesion: 0.17
Nodes (5): CardRepository, EntryRepository, Service, NewService(), validateCardTerms()

### Community 81 - "com.finankal:finankal"
Cohesion: 0.38
Nodes (3): dev.sh script, start(), t()

### Community 82 - "interest_test.go"
Cohesion: 0.44
Nodes (9): amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday(), TestLeftWithoutInterestAndOnSchedule() (+1 more)

### Community 84 - "grpc"
Cohesion: 0.50
Nodes (3): host, grpc, client

### Community 85 - "springdoc"
Cohesion: 0.17
Nodes (11): enabled, host, import, grpc, client, spring, config, springdoc (+3 more)

### Community 86 - "finankal-ui SvelteKit Project"
Cohesion: 0.67
Nodes (3): finankal-ui SvelteKit Project, SvelteKit HTML Shell Template, Allow-All Crawl Policy

### Community 91 - "lombok.Data"
Cohesion: 0.07
Nodes (9): CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto, TransactionPageDto (+1 more)

### Community 98 - "service_test.go"
Cohesion: 0.29
Nodes (9): datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules(), TestPrincipal() (+1 more)

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.16
Nodes (9): Flow, { history = [], gains = [], weeklyGains = [], dailyGains = [] }, period, PERIODS, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth() (+1 more)

### Community 101 - "credit/service_integration_test.go"
Cohesion: 0.31
Nodes (14): amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure(), TestCreditLimitIsEnforced() (+6 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.10
Nodes (20): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Bank, BDO (+12 more)

### Community 107 - "NetWorthChart.svelte"
Cohesion: 0.17
Nodes (12): area, compact, coords, { daily = [], weekly = [], monthly = [] }, line, period, PERIODS, Point (+4 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "UnimplementedFinanceEngineServer"
Cohesion: 0.09
Nodes (8): UnimplementedFinanceEngineServer, NewFinanceEngineClient(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer, UnsafeFinanceEngineServer

### Community 117 - "dateCardPlans"
Cohesion: 0.32
Nodes (6): billedInstallments(), dateCardPlans(), payInstallments(), TestBilledInstallments(), calendarDate(), billedInstallment

### Community 131 - "MariScreenshotParser"
Cohesion: 0.29
Nodes (5): Accounts, Key, MariScreenshotParser, Partial, MariScreenshotParserTest

### Community 139 - "vite.config.ts"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 146 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.10
Nodes (3): file_finance_proto_init(), init(), StatementRow

## Knowledge Gaps
- **25 isolated node(s):** `MARIBANK`, `BDO`, `MAYA`, `GCASH`, `GOTYME` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1000 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **63 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `counterpart()` connect `statement/repository.go` to `context.Context`, `context.Context`, `dateCardPlans`?**
  _High betweenness centrality (0.179) - this node is a cross-community bridge._
- **What connects `MARIBANK`, `BDO`, `MAYA` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CreateTransactionRequest` be split into smaller, more focused modules?**
  _Cohesion score 0.1341991341991342 - nodes in this community are weakly interconnected._
- **Why does `UserService` connect `Create Credit Card RPC` to `UserService.java`, `StatementImportController.java`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.050817160367722165 - nodes in this community are weakly interconnected._
- **Why does `Bank` connect `StatementImportController.java` to `BankStatementParser`, `bigdecimal`, `MayaScreenshotParserTest.java`, `UserService.java`, `User Transactions RPC`?**
  _High betweenness centrality (0.022) - this node is a cross-community bridge._
- **Should `users/service_integration_test.go` be split into smaller, more focused modules?**
  _Cohesion score 0.11740890688259109 - nodes in this community are weakly interconnected._