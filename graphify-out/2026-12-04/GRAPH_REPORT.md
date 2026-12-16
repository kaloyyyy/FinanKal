# Graph Report - FinanKal  (2026-12-04)

## Corpus Check
- 234 files · ~148,050 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .example 2, .iml 2)

## Summary
- 3052 nodes · 7853 edges · 138 communities (78 shown, 60 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 499 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `88059b52`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .GetPayables
- context.Context
- users/service_integration_test.go
- GetUserTransactionsRequest
- AccountDeadlines.svelte
- currency.ts
- Ledger Entries RPC
- new/+page.svelte
- google.golang.org/protobuf/reflect/protoreflect.Message
- main.go
- ImportLoanRequest
- ImportBankStatementRequest
- Bill
- TransactionEntry
- Spring DTO Mappers
- Server
- ListBankStatementsResponse
- Create Credit Card RPC
- oidc.ts
- Spring Transaction Requests
- google.golang.org/protobuf/reflect/protoreflect.Message
- Pay Statement RPC
- UserService.java
- ApiSecurityTest.java
- Get Transaction RPC
- Auth0Admin.java
- context.Context
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- UserController.java
- CreateCreditCardRequest
- StatementXlsxText
- StatementCsvText
- UpdateCreditCardRequest
- devDependencies
- toStatus
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- statement/repository.go
- api
- GetAccountSummaryRequest
- PayablesCard.svelte
- bigdecimal
- import/+page.server.ts
- InvalidateCreditCard
- accounts/[id]/+page.svelte
- context.Context
- time.Time
- GetProfileRequest
- ResolveUserRequest
- CreateInstallmentsRequest
- transactions/[id]/+page.svelte
- ScheduleRepository
- GetLoanRequest
- routes/+page.server.ts
- TransactionEditForm.svelte
- ImportBankStatementResponse
- ClearUserTransactionsRequest
- DeleteInstallmentsRequest
- Spring Boot Entrypoint
- Dashboard Page Loader
- transactions/+page.svelte
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- testing.T
- ExportUserDataRequest
- file_finance_proto_rawDescGZIP
- DeleteUserRequest
- spring
- SecurityConfig.java
- RecentTransaction
- GetRecentTransactionsRequest
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- AccountType
- CardRepository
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
- CreateTransactionRequest
- ForecastCharts.svelte
- credit/service_integration_test.go
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- StatementImportController.java
- Server
- oidc.ts
- svelte
- main.go
- PayCreditCardStatementRequest
- PayablesCard.svelte
- MayaScreenshotParserTest.java
- FinanceEngineServer
- UnimplementedFinanceEngineServer
- MovableClock
- Claims
- checkEdit
- dateCardPlans
- FinanceEngineClient
- entry
- DeleteLoanRequest
- MariScreenshotParser
- GetBalanceRequest
- DeleteTransactionRequest
- file_finance_proto_rawDescGZIP
- migrate_to_cloud.sh
- UpdateInstallmentsRequest
- TransactionResponse

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 84 edges
2. `Server` - 50 edges
3. `UnimplementedFinanceEngineServer` - 42 edges
4. `FinanceEngineServer` - 41 edges
5. `toStatus()` - 41 edges
6. `FinanceEngineClient` - 40 edges
7. `financeEngineClient` - 40 edges
8. `Line` - 38 edges
9. `parseID()` - 38 edges
10. `setup()` - 35 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `GET()` --calls--> `loginRedirect()`  [EXTRACTED]
  finankal-ui/src/routes/auth/login/+server.ts → finankal-ui/src/lib/server/auth/oidc.ts
- `TestAppRoleNormalUse()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/app_role_integration_test.go → engine-go/internal/statement/repository.go
- `seedUser()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/ownership_integration_test.go → engine-go/internal/statement/repository.go
- `Seed()` --calls--> `account`  [INFERRED]
  engine-go/internal/testdb/testdb.go → engine-go/internal/statement/repository.go

## Import Cycles
- 2-file cycle: `engine-go/internal/db/rls_integration_test.go -> engine-go/internal/testdb/testdb.go -> engine-go/internal/db/rls_integration_test.go`

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (138 total, 60 thin omitted)

### Community 0 - ".GetPayables"
Cohesion: 0.10
Nodes (17): book(), booked(), dayStart(), ensureAccount(), entries(), Service, loanDues(), loanPayments() (+9 more)

### Community 1 - "context.Context"
Cohesion: 0.06
Nodes (24): CreditCardStatement, fixture, StatementRepository, StatementStatus, GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey() (+16 more)

### Community 2 - "users/service_integration_test.go"
Cohesion: 0.12
Nodes (22): userKey, TestClearTransactionsKeepsAccounts(), CheckNoRLSBypass(), PoolConfig(), WithUser(), count(), TestBypassRoleRefused(), TestConnectionForgetsUser() (+14 more)

### Community 4 - "AccountDeadlines.svelte"
Cohesion: 0.08
Nodes (17): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, billed = [], isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+9 more)

### Community 5 - "currency.ts"
Cohesion: 0.06
Nodes (36): lucide-svelte@^1.0.1, { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible (+28 more)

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

### Community 8 - "google.golang.org/protobuf/reflect/protoreflect.Message"
Cohesion: 0.05
Nodes (5): GetPayablesRequest, GetUserAccountsRequest, GetUserAccountsResponse, Account, Entry

### Community 9 - "main.go"
Cohesion: 0.28
Nodes (4): validateCardRules(), last4(), kindName(), last4()

### Community 11 - "ImportBankStatementRequest"
Cohesion: 0.15
Nodes (3): parseAmount(), parseOptionalAmount(), ImportBankStatementRequest

### Community 12 - "Bill"
Cohesion: 0.23
Nodes (8): Bill, CardPayment, querier, AllocatePayments(), SettleInstallmentsTx(), UpsertBillTx(), userBills(), userCardPayments()

### Community 13 - "TransactionEntry"
Cohesion: 0.08
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.08
Nodes (8): TransactionController, CreateTransactionEntryDto, CreateTransactionRequestDto, LedgerEntryDto, TransactionDto, TransactionPageDto, TransactionMapper, TransactionService

### Community 15 - "Server"
Cohesion: 0.11
Nodes (31): EntryRepository, TestAppRoleNormalUse(), main(), newTestServer(), seedRPCs(), seedUser(), serverOn(), sha() (+23 more)

### Community 16 - "ListBankStatementsResponse"
Cohesion: 0.07
Nodes (3): ListBankStatementsRequest, ListBankStatementsResponse, BankStatementSummary

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.05
Nodes (8): GlobalExceptionHandler, StatementNameRequest, UserController, Link, Paikot, PayableDto, ProfileDto, UserService

### Community 18 - "oidc.ts"
Cohesion: 0.22
Nodes (15): handle(), authSecret(), sessionCookieOptions, inflight, needsRefresh(), openSession(), refreshOnce(), sealSession() (+7 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "google.golang.org/protobuf/reflect/protoreflect.Message"
Cohesion: 0.08
Nodes (3): GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 26 - "context.Context"
Cohesion: 0.09
Nodes (38): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_DeleteUser_Handler() (+30 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.22
Nodes (3): Line, BankStatementParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.09
Nodes (29): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, jose@^6.2.19 (+21 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.12
Nodes (16): add(), bank, canImport, { data, form }, dragging, fileError, fileInput, files (+8 more)

### Community 31 - "UserController.java"
Cohesion: 0.08
Nodes (9): AccountController, LedgerEntryController, AccountDto, AccountMapper, Auth0Admin, Entry, UserDirectory, UserFilter (+1 more)

### Community 36 - "devDependencies"
Cohesion: 0.07
Nodes (31): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/adapter-auto@^7.0.1, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+23 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (46): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+38 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.09
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "statement/repository.go"
Cohesion: 0.06
Nodes (43): TestLearnedCategoryNeedsAClearMajority(), accountNamed(), alike(), alnum(), balanceBefore(), better(), categoryFor(), categoryRules() (+35 more)

### Community 41 - "api"
Cohesion: 0.07
Nodes (53): @sveltejs/kit@^2.63.0, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails (+45 more)

### Community 43 - "PayablesCard.svelte"
Cohesion: 0.13
Nodes (15): cardPlans, dueNextMonth, dues, forecastPositions, month(), nextInstallments, planDues(), plansKey (+7 more)

### Community 44 - "bigdecimal"
Cohesion: 0.06
Nodes (7): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, Result, MariScreenshotParserTest

### Community 45 - "import/+page.server.ts"
Cohesion: 0.17
Nodes (15): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportResult, ChecklistCell, ChecklistRow (+7 more)

### Community 46 - "InvalidateCreditCard"
Cohesion: 0.24
Nodes (5): CreditCardPaymentRequest, deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), validateCardTerms()

### Community 47 - "accounts/[id]/+page.svelte"
Cohesion: 0.08
Nodes (27): badge, Icon, MONEY, { name, type }, tint, largest, lines, sides (+19 more)

### Community 48 - "context.Context"
Cohesion: 0.07
Nodes (6): UserFrom(), AccountNamedTx(), LedgerRepository, Entry, EntryType, MoneyFlow

### Community 49 - "time.Time"
Cohesion: 0.10
Nodes (37): BillingCycle, CardOwing, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink, CalculateBillingCycle(), CalculateDueDate() (+29 more)

### Community 53 - "transactions/[id]/+page.svelte"
Cohesion: 0.15
Nodes (7): { title, description, children }, balanced, currency, { data, form }, editing, totalCredit, totalDebit

### Community 54 - "ScheduleRepository"
Cohesion: 0.12
Nodes (7): collectOccurrences(), scanOccurrence(), scanSchedule(), Service, ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 55 - "GetLoanRequest"
Cohesion: 0.17
Nodes (5): TestToStatus(), TestToStatusHidesUnexpectedErrors(), toStatus(), GetLoanRequest, LogPgError()

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.15
Nodes (25): cards, cents(), debts, links, months, {
        paikot,
        plain,
        paikotNow,
        plainNow,
        month,
        moves,
        accounts,
        error = ""
    }, payWindow(), soon (+17 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.05
Nodes (34): amount, busy, close(), closed(), detail, dialog, docked, editing (+26 more)

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "transactions/+page.svelte"
Cohesion: 0.14
Nodes (15): Transaction, accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days (+7 more)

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
Cohesion: 0.11
Nodes (44): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles() (+36 more)

### Community 69 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.11
Nodes (3): file_finance_proto_rawDescGZIP(), HealthRequest, HealthResponse

### Community 70 - "DeleteUserRequest"
Cohesion: 0.12
Nodes (4): UnimplementedFinanceEngineServer, DeleteUserRequest, DeleteUserResponse, UnsafeFinanceEngineServer

### Community 71 - "spring"
Cohesion: 0.06
Nodes (30): enabled, name, auth0, domain, management, port, finankal, rate-limit (+22 more)

### Community 72 - "SecurityConfig.java"
Cohesion: 0.09
Nodes (6): GrpcClientConfig, SecurityConfig, RateLimiter, Window, MutableClock, RateLimiterTest

### Community 73 - "RecentTransaction"
Cohesion: 0.10
Nodes (3): file_finance_proto_init(), init(), RecentTransaction

### Community 75 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.08
Nodes (4): parseDate(), LoanDetails, UpdateLoanRequest, UpdateLoanResponse

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (17): columnOf(), COLUMNS, Flow, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode (+9 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.20
Nodes (10): scripts, build, check, check:watch, dev, format, lint, prepare (+2 more)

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
Nodes (10): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto (+2 more)

### Community 98 - "service_test.go"
Cohesion: 0.29
Nodes (9): datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules(), TestPrincipal() (+1 more)

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.16
Nodes (9): Flow, { history = [], gains = [], weeklyGains = [], dailyGains = [] }, period, PERIODS, Point, FORECAST_MONTHS, FORECAST_START, forecastNetWorth() (+1 more)

### Community 101 - "credit/service_integration_test.go"
Cohesion: 0.26
Nodes (13): amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure(), TestCreditLimitIsEnforced(), TestLedgerKeepsTheGivenTransactionDate() (+5 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.08
Nodes (21): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Bank (+13 more)

### Community 104 - "Server"
Cohesion: 0.12
Nodes (3): parseID(), RecordCreditCardTransactionRequest, RecordCreditCardTransactionResponse

### Community 105 - "oidc.ts"
Cohesion: 0.28
Nodes (11): completeLogin(), loginRedirect(), logoutUrl(), oidc(), originFor(), refreshSession(), safePath(), SESSION_COOKIE (+3 more)

### Community 106 - "svelte"
Cohesion: 0.33
Nodes (5): svelte@^5.56.1, account, loading, AccountDto, svelte

### Community 107 - "main.go"
Cohesion: 0.09
Nodes (8): TestUserInterceptor(), loadEnvFromRepoRoot(), userInterceptor(), getEnv(), getEnvInt(), NewRedis(), TestMatchInstallments(), TestTakeExistingMatchesATransferThatIncludesTheFee()

### Community 109 - "PayablesCard.svelte"
Cohesion: 0.08
Nodes (30): active, picked, { slides }, loadNetPositions(), applyPaikot(), cardLimits(), coverage(), ForecastMonth (+22 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 117 - "dateCardPlans"
Cohesion: 0.38
Nodes (5): billedInstallments(), dateCardPlans(), payInstallments(), TestBilledInstallments(), billedInstallment

### Community 118 - "FinanceEngineClient"
Cohesion: 0.50
Nodes (3): NewFinanceEngineClient(), FinanceEngineClient, financeEngineClient

### Community 131 - "MariScreenshotParser"
Cohesion: 0.50
Nodes (3): Key, MariScreenshotParser, Partial

### Community 155 - "UpdateInstallmentsRequest"
Cohesion: 0.09
Nodes (3): UpdateInstallmentsRequest, UpdateInstallmentsResponse, Installment

### Community 167 - "TransactionResponse"
Cohesion: 0.13
Nodes (3): toProtoTransaction(), GetTransactionRequest, TransactionResponse

## Knowledge Gaps
- **25 isolated node(s):** `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO`, `BPI` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 992 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **60 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GetUserTotalResponse` connect `UnimplementedFinanceEngineServer` to `google.golang.org/protobuf/reflect/protoreflect.Message`, `RecentTransaction`, `Pay Statement RPC`?**
  _High betweenness centrality (0.013) - this node is a cross-community bridge._
- **What connects `ALREADY_IMPORTED`, `FAILED`, `IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `.GetPayables` be split into smaller, more focused modules?**
  _Cohesion score 0.10344827586206896 - nodes in this community are weakly interconnected._
- **Why does `LedgerEntry` connect `google.golang.org/protobuf/reflect/protoreflect.Message` to `google.golang.org/protobuf/reflect/protoreflect.Message`, `RecentTransaction`, `Pay Statement RPC`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.06189640035118525 - nodes in this community are weakly interconnected._
- **Why does `fixture` connect `context.Context` to `testing.T`, `credit/service_integration_test.go`, `main.go`, `Server`, `context.Context`?**
  _High betweenness centrality (0.011) - this node is a cross-community bridge._
- **Should `users/service_integration_test.go` be split into smaller, more focused modules?**
  _Cohesion score 0.11538461538461539 - nodes in this community are weakly interconnected._