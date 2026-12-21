# Graph Report - FinanKal  (2026-12-17)

## Corpus Check
- 236 files · ~151,026 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .example 2, .iml 2)

## Summary
- 3080 nodes · 7871 edges · 153 communities (75 shown, 78 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 503 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `bac0b1c4`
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
- hooks.server.ts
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
- Service
- LedgerRepository
- CreateCreditCardRequest
- StatementXlsxText
- StatementCsvText
- time.Time
- devDependencies
- toStatus
- InstallmentDialog.svelte
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- statement/repository.go
- api
- GetAccountSummaryRequest
- PayablesCard.svelte
- bigdecimal
- import/+page.server.ts
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- stores/account.ts
- github.com/shopspring/decimal.Decimal
- GetProfileRequest
- ResolveUserRequest
- CreateInstallmentsRequest
- ScheduleRepository
- GetLoanRequest
- routes/+page.server.ts
- TransactionEditForm.svelte
- org.springframework.stereotype.Service
- ClearUserTransactionsRequest
- DeleteInstallmentsRequest
- org.springframework.http.ResponseEntity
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
- finance.pb.go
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
- ForecastCharts.svelte
- credit/service_integration_test.go
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- StatementImportController.java
- RecordCreditCardTransactionRequest
- UpdateCreditCardRequest
- GetUserAccountsResponse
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
- ListBankStatementsResponse
- main.go
- GetBalanceRequest
- Server
- DeleteTransactionRequest
- StatementImageText.java
- transactions/+page.svelte
- vite.config.ts
- .getStatement
- import/+page.svelte
- .OpenBills
- TransactionEntry
- TestOtherUsersIDsLookMissing
- file_finance_proto_rawDescGZIP
- migrate_to_cloud.sh
- finance.pb.go
- UnimplementedFinanceEngineServer
- billing_test.go
- redis.go

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 84 edges
2. `Server` - 50 edges
3. `UnimplementedFinanceEngineServer` - 42 edges
4. `FinanceEngineServer` - 41 edges
5. `toStatus()` - 41 edges
6. `FinanceEngineClient` - 40 edges
7. `financeEngineClient` - 40 edges
8. `parseID()` - 38 edges
9. `setup()` - 36 edges
10. `Line` - 34 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestStatementDateMovesOffWeekends()` --calls--> `StatementDateIn()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `TestCalculateDueDateRules()` --calls--> `CalculateDueDate()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go
- `userBills()` --calls--> `CalculateDueDate()`  [INFERRED]
  engine-go/internal/credit/bills.go → engine-go/internal/credit/billing.go

## Import Cycles
- 2-file cycle: `engine-go/internal/db/rls_integration_test.go -> engine-go/internal/testdb/testdb.go -> engine-go/internal/db/rls_integration_test.go`

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (153 total, 78 thin omitted)

### Community 1 - "context.Context"
Cohesion: 0.07
Nodes (22): fixture, GetOrLoad(), accountKeys(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), userKeys(), AccountBalanceKey() (+14 more)

### Community 2 - "users/service_integration_test.go"
Cohesion: 0.14
Nodes (22): userKey, CheckNoRLSBypass(), PoolConfig(), WithUser(), count(), TestBypassRoleRefused(), TestConnectionForgetsUser(), TestEveryTableHasForcedRLS() (+14 more)

### Community 3 - "TransactionResponse"
Cohesion: 0.07
Nodes (5): toProtoTransaction(), GetTransactionRequest, GetUserTransactionsRequest, GetUserTransactionsResponse, TransactionResponse

### Community 4 - "AccountDeadlines.svelte"
Cohesion: 0.06
Nodes (26): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, billed = [], isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+18 more)

### Community 5 - "accounts/+page.svelte"
Cohesion: 0.04
Nodes (52): lucide-svelte@^1.0.1, badge, Icon, MONEY, { name, type }, tint, { accounts, current }, groups (+44 more)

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

### Community 12 - "StatementRepository"
Cohesion: 0.23
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.09
Nodes (7): TransactionController, CreateTransactionEntryDto, CreateTransactionRequestDto, RecentTransactionDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "Server"
Cohesion: 0.13
Nodes (20): EntryRepository, loadEnvFromRepoRoot(), main(), serverOn(), NewServer(), NewCardRepository(), NewEntryRepository(), NewService() (+12 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.05
Nodes (9): StatementNameRequest, UserController, Link, Paikot, PayableDto, ProfileDto, Entry, UserDirectory (+1 more)

### Community 18 - "hooks.server.ts"
Cohesion: 0.13
Nodes (28): handle(), authSecret(), completeLogin(), loginRedirect(), logoutUrl(), oidc(), originFor(), refreshSession() (+20 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.08
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.08
Nodes (3): GetLedgerEntriesRequest, GetLedgerEntriesResponse, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.05
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "UserService.java"
Cohesion: 0.10
Nodes (5): AccountController, CreditCardController, LedgerEntryController, UserFilter, CreditCardService

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 26 - "context.Context"
Cohesion: 0.09
Nodes (38): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_DeleteUser_Handler() (+30 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.20
Nodes (4): Line, Result, BankStatementParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (27): dependencies, axios@^1.19.0, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, jose@^6.2.19, openid-client@^6.9.1 (+19 more)

### Community 30 - "Service"
Cohesion: 0.11
Nodes (16): book(), booked(), dayStart(), ensureAccount(), entries(), Service, loanDues(), loanPayments() (+8 more)

### Community 31 - "LedgerRepository"
Cohesion: 0.11
Nodes (4): AccountNamedTx(), LedgerRepository, Service, accountNamed()

### Community 35 - "time.Time"
Cohesion: 0.15
Nodes (21): BillingCycle, CardOwing, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink, CalculateBillingCycle(), CalculateDueDate() (+13 more)

### Community 36 - "devDependencies"
Cohesion: 0.08
Nodes (25): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0 (+17 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.09
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "statement/repository.go"
Cohesion: 0.06
Nodes (53): TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), alike(), alnum(), balanceBefore(), better(), categoryFor() (+45 more)

### Community 41 - "api"
Cohesion: 0.06
Nodes (54): {
        transactions = []
    }, CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails (+46 more)

### Community 43 - "PayablesCard.svelte"
Cohesion: 0.09
Nodes (28): cardPlans, dueNextMonth, dues, forecastPositions, month(), nextInstallments, planDues(), plansKey (+20 more)

### Community 44 - "bigdecimal"
Cohesion: 0.07
Nodes (5): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto

### Community 45 - "import/+page.server.ts"
Cohesion: 0.17
Nodes (15): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportResult, ChecklistCell, ChecklistRow (+7 more)

### Community 47 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.13
Nodes (3): UpdateInstallmentsRequest, UpdateInstallmentsResponse, Installment

### Community 48 - "stores/account.ts"
Cohesion: 0.50
Nodes (3): account, loading, AccountDto

### Community 49 - "github.com/shopspring/decimal.Decimal"
Cohesion: 0.12
Nodes (23): CreditCardPaymentRequest, Service, validateAmount(), AccountType, asked(), Charges(), covered(), Left() (+15 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.14
Nodes (7): collectOccurrences(), Payable, scanOccurrence(), scanSchedule(), ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.31
Nodes (15): getLedgerEntries(), getRecentTransactions(), formatDate(), formatMonth(), parts, actions, dayOf(), lastDays() (+7 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.04
Nodes (43): svelte@^5.56.1, { title, description, children }, amount, busy, close(), closed(), detail, dialog (+35 more)

### Community 58 - "org.springframework.stereotype.Service"
Cohesion: 0.11
Nodes (5): AccountDto, LedgerEntryDto, AccountMapper, AccountService, LedgerEntryService

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.09
Nodes (30): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+22 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "testing.T"
Cohesion: 0.09
Nodes (40): clampLimit(), parseOptionalAmount(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), date(), money() (+32 more)

### Community 68 - "ExportUserDataRequest"
Cohesion: 0.10
Nodes (3): file_finance_proto_rawDescGZIP(), ExportUserDataRequest, ExportUserDataResponse

### Community 71 - "spring"
Cohesion: 0.06
Nodes (30): enabled, name, auth0, domain, management, port, finankal, rate-limit (+22 more)

### Community 72 - "SecurityConfig.java"
Cohesion: 0.09
Nodes (6): GrpcClientConfig, SecurityConfig, RateLimiter, Window, MutableClock, RateLimiterTest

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
Cohesion: 0.08
Nodes (8): CreateCreditCardRequestDto, CreateCreditCardResponseDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto, TransactionPageDto, CreditCardMapper

### Community 98 - "service_test.go"
Cohesion: 0.39
Nodes (6): day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules(), TestPrincipal(), TestValidateInstallments()

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.14
Nodes (11): chart.js@^4.5.1, Flow, { history = [], gains = [], weeklyGains = [], dailyGains = [] }, period, PERIODS, Point, FORECAST_MONTHS, FORECAST_START (+3 more)

### Community 101 - "credit/service_integration_test.go"
Cohesion: 0.24
Nodes (14): amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure(), TestCreditLimitIsEnforced() (+6 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.10
Nodes (20): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Bank, BDO (+12 more)

### Community 107 - "NetWorthChart.svelte"
Cohesion: 0.14
Nodes (13): area, compact, coords, { daily = [], weekly = [], monthly = [] }, line, period, PERIODS, Point (+5 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 112 - "UnimplementedFinanceEngineServer"
Cohesion: 0.11
Nodes (5): NewFinanceEngineClient(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient

### Community 117 - "dateCardPlans"
Cohesion: 0.38
Nodes (5): billedInstallments(), dateCardPlans(), payInstallments(), TestBilledInstallments(), billedInstallment

### Community 131 - "MariScreenshotParser"
Cohesion: 0.26
Nodes (5): Accounts, Key, MariScreenshotParser, Partial, MariScreenshotParserTest

### Community 133 - "main.go"
Cohesion: 0.11
Nodes (6): TestUserInterceptor(), userInterceptor(), TestMatchInstallments(), TestMonthlyInterestLeftSubtractsTheDailyRows(), TestTakeExistingMatchesATransferThatIncludesTheFee(), TestTakePostedMatchesACardPurchaseAcrossItsPostingDate()

### Community 135 - "Server"
Cohesion: 0.27
Nodes (6): seedRPCs(), parseAmount(), parseID(), toStatus(), LogPgError(), Server

### Community 138 - "transactions/+page.svelte"
Cohesion: 0.15
Nodes (14): accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days, describe() (+6 more)

### Community 139 - "vite.config.ts"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 142 - "import/+page.svelte"
Cohesion: 0.12
Nodes (13): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+5 more)

### Community 143 - ".OpenBills"
Cohesion: 0.24
Nodes (10): Bill, CardPayment, querier, AllocatePayments(), Service, SettleInstallmentsTx(), UpsertBillTx(), userBills() (+2 more)

### Community 145 - "TestOtherUsersIDsLookMissing"
Cohesion: 0.27
Nodes (10): TestAppRoleNormalUse(), newTestServer(), seedUser(), sha(), snapshot(), TestNewCardAccountBelongsToCaller(), TestOtherUsersIDsLookMissing(), testRedis() (+2 more)

### Community 149 - "UnimplementedFinanceEngineServer"
Cohesion: 0.22
Nodes (4): UnimplementedFinanceEngineServer, RegisterFinanceEngineServer(), FinanceEngineServer, UnsafeFinanceEngineServer

### Community 150 - "billing_test.go"
Cohesion: 0.42
Nodes (8): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestCurrentCyclesKeepsAClosedCycleNotImportedYet(), TestPaikotRoll(), TestStatementDateMovesOffWeekends()

### Community 151 - "redis.go"
Cohesion: 0.38
Nodes (3): getEnv(), getEnvInt(), NewRedis()

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1002 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **78 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `counterpart()` connect `statement/repository.go` to `context.Context`, `LedgerRepository`?**
  _High betweenness centrality (0.201) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CreateTransactionRequest` be split into smaller, more focused modules?**
  _Cohesion score 0.12857142857142856 - nodes in this community are weakly interconnected._
- **Why does `Bank` connect `StatementImportController.java` to `BankStatementParser`, `bigdecimal`, `MayaScreenshotParserTest.java`, `Spring Transaction Requests`, `UserService.java`, `User Transactions RPC`?**
  _High betweenness centrality (0.024) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.06826923076923076 - nodes in this community are weakly interconnected._
- **Why does `transferFee()` connect `statement/repository.go` to `github.com/shopspring/decimal.Decimal`?**
  _High betweenness centrality (0.022) - this node is a cross-community bridge._
- **Should `users/service_integration_test.go` be split into smaller, more focused modules?**
  _Cohesion score 0.1408199643493761 - nodes in this community are weakly interconnected._