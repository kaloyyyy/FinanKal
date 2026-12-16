# Graph Report - FinanKal  (2026-12-14)

## Corpus Check
- 234 files · ~148,547 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .example 2, .iml 2)

## Summary
- 3060 nodes · 7858 edges · 146 communities (76 shown, 70 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 500 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `78252754`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Bank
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
- StatementRepository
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
- bigdecimal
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
- google.golang.org/protobuf/runtime/protoimpl.UnknownFields
- statement/repository.go
- api
- GetAccountSummaryResponse
- PayablesCard.svelte
- import/+page.server.ts
- google.golang.org/protobuf/reflect/protoreflect.Message
- accounts/[id]/+page.svelte
- context.Context
- time.Time
- GetProfileRequest
- ResolveUserRequest
- CreateInstallmentsRequest
- statement/repository.go
- ScheduleRepository
- GetLoanRequest
- routes/+page.server.ts
- TransactionEditForm.svelte
- transactions.ts
- file_finance_proto_rawDescGZIP
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- @sveltejs/kit
- Dashboard Page Loader
- transactions/+page.svelte
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- testing.T
- ExportUserDataRequest
- google.golang.org/protobuf/runtime/protoimpl.MessageState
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
- TransactionDrawer.svelte
- ForecastCharts.svelte
- credit/service_integration_test.go
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- StatementImportController.java
- finance.pb.go
- StatementImageText.java
- RateLimiter
- NetWorthChart.svelte
- PayCreditCardStatementRequest
- accounts/+page.svelte
- MayaScreenshotParserTest.java
- settings/+page.server.ts
- context.Context
- MovableClock
- Claims
- checkEdit
- dateCardPlans
- GetMoneyFlowsRequest
- entry
- DeleteLoanRequest
- MariScreenshotParser
- Profile
- Entry
- GetBalanceRequest
- GetAccountSummaryRequest
- DeleteTransactionRequest
- GetCreditCardStatementRequest
- ListBankStatementsRequest
- vite.config.ts
- @sveltejs/vite-plugin-svelte@^7.1.2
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
8. `parseID()` - 38 edges
9. `setup()` - 35 edges
10. `Line` - 34 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `TestAppRoleNormalUse()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/app_role_integration_test.go → engine-go/internal/statement/repository.go
- `seedUser()` --calls--> `account`  [INFERRED]
  engine-go/cmd/server/ownership_integration_test.go → engine-go/internal/statement/repository.go
- `Seed()` --calls--> `account`  [INFERRED]
  engine-go/internal/testdb/testdb.go → engine-go/internal/statement/repository.go
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go

## Import Cycles
- 2-file cycle: `engine-go/internal/db/rls_integration_test.go -> engine-go/internal/testdb/testdb.go -> engine-go/internal/db/rls_integration_test.go`

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (146 total, 70 thin omitted)

### Community 0 - "Bank"
Cohesion: 0.09
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 1 - "context.Context"
Cohesion: 0.05
Nodes (32): CreditCardPaymentRequest, fixture, sha(), TestOtherUsersIDsLookMissing(), NewServer(), toProtoTransaction(), GetOrLoad(), accountKeys() (+24 more)

### Community 2 - "users/service_integration_test.go"
Cohesion: 0.10
Nodes (29): userKey, TestAppRoleNormalUse(), TestUserInterceptor(), userInterceptor(), snapshot(), CheckNoRLSBypass(), LogPgError(), NewDB() (+21 more)

### Community 4 - "AccountDeadlines.svelte"
Cohesion: 0.09
Nodes (16): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, billed = [], isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+8 more)

### Community 5 - "currency.ts"
Cohesion: 0.09
Nodes (21): { accounts, current }, groups, colors, { type }, { accounts = [] }, icons, visible, {
        transactions = []
    } (+13 more)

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

### Community 9 - "main.go"
Cohesion: 0.21
Nodes (3): validateCardRules(), last4(), Profile

### Community 10 - "ImportLoanRequest"
Cohesion: 0.12
Nodes (3): parseDate(), ImportLoanRequest, ImportLoanResponse

### Community 12 - "StatementRepository"
Cohesion: 0.23
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 13 - "TransactionEntry"
Cohesion: 0.07
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (5): TransactionController, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "Server"
Cohesion: 0.09
Nodes (24): EntryRepository, loadEnvFromRepoRoot(), main(), newTestServer(), seedUser(), serverOn(), TestNewCardAccountBelongsToCaller(), testRedis() (+16 more)

### Community 16 - "ListBankStatementsResponse"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, ListBankStatementsResponse, RecordCreditCardTransactionRequest, BankStatementSummary

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.05
Nodes (8): GlobalExceptionHandler, StatementNameRequest, UserController, Link, Paikot, PayableDto, ProfileDto, UserService

### Community 18 - "oidc.ts"
Cohesion: 0.14
Nodes (27): handle(), authSecret(), completeLogin(), loginRedirect(), logoutUrl(), oidc(), originFor(), refreshSession() (+19 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 22 - "UserService.java"
Cohesion: 0.12
Nodes (6): AccountController, LedgerEntryController, AccountDto, LedgerEntryDto, AccountService, LedgerEntryService

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 25 - "bigdecimal"
Cohesion: 0.11
Nodes (7): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, LoanDetailsDto, MoneyFlowDto, RecentTransactionDto, AccountMapper

### Community 26 - "context.Context"
Cohesion: 0.07
Nodes (41): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_DeleteUser_Handler() (+33 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.10
Nodes (11): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Line, Result, Row (+3 more)

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.09
Nodes (29): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, jose@^6.2.19 (+21 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.12
Nodes (16): add(), bank, canImport, { data, form }, dragging, fileError, fileInput, files (+8 more)

### Community 31 - "UserController.java"
Cohesion: 0.09
Nodes (6): CreditCardController, Auth0Admin, Entry, UserDirectory, UserFilter, CreditCardService

### Community 36 - "devDependencies"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "google.golang.org/protobuf/runtime/protoimpl.UnknownFields"
Cohesion: 0.10
Nodes (3): ClearUserTransactionsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "statement/repository.go"
Cohesion: 0.06
Nodes (32): parseOptionalAmount(), AccountType, alike(), balanceBefore(), better(), categoryRules(), counterpart(), deleteOpeningBalances() (+24 more)

### Community 41 - "api"
Cohesion: 0.15
Nodes (22): CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), LoanDetails, updateCreditCard(), updateLoanDetails() (+14 more)

### Community 43 - "PayablesCard.svelte"
Cohesion: 0.06
Nodes (39): active, picked, { slides }, largest, sides, {
        tile,
        slices = {}
    }, { tile, large = false }, cards (+31 more)

### Community 45 - "import/+page.server.ts"
Cohesion: 0.15
Nodes (16): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportResult, ApiError, ChecklistCell (+8 more)

### Community 46 - "google.golang.org/protobuf/reflect/protoreflect.Message"
Cohesion: 0.07
Nodes (3): CreateCreditCardResponse, DeleteInstallmentsResponse, PayCreditCardStatementResponse

### Community 47 - "accounts/[id]/+page.svelte"
Cohesion: 0.09
Nodes (24): lucide-svelte@^1.0.1, badge, Icon, MONEY, { name, type }, tint, lines, bankBackground() (+16 more)

### Community 48 - "context.Context"
Cohesion: 0.10
Nodes (5): AccountNamedTx(), LedgerRepository, accountNamed(), Entry, EntryType

### Community 49 - "time.Time"
Cohesion: 0.06
Nodes (60): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink (+52 more)

### Community 53 - "statement/repository.go"
Cohesion: 0.14
Nodes (16): TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber(), TestNamesMariBankBySeaBankCode(), alnum(), categoryFor(), learnedCategories(), learnedKey(), lockAccount() (+8 more)

### Community 54 - "ScheduleRepository"
Cohesion: 0.15
Nodes (6): collectOccurrences(), scanOccurrence(), scanSchedule(), ScheduledTransaction, ScheduledTransactionOccurrence, ScheduleRepository

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.33
Nodes (13): getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), actions, dayOf(), lastDays(), lastMonths(), lastWeeks() (+5 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.06
Nodes (26): adding, adjusted, balanced, credits, debits, Draft, draft, fee (+18 more)

### Community 58 - "transactions.ts"
Cohesion: 0.15
Nodes (18): getUserAccounts(), clearUserTransactions(), createTransaction(), deleteTransaction(), getTransaction(), getUserTransactions(), rejection(), TransactionEntry (+10 more)

### Community 59 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.09
Nodes (3): file_finance_proto_rawDescGZIP(), ClearUserTransactionsResponse, GetLedgerEntriesRequest

### Community 60 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.10
Nodes (3): DeleteInstallmentsRequest, GetUserAccountsRequest, HealthRequest

### Community 61 - "@sveltejs/kit"
Cohesion: 0.18
Nodes (12): getMoneyFlows(), loadNetPositions(), Flow, applyPaikot(), cardLimits(), monthKey(), netPositions(), summarizePayables() (+4 more)

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "transactions/+page.svelte"
Cohesion: 0.14
Nodes (15): Transaction, accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days (+7 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.17
Nodes (20): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+12 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "testing.T"
Cohesion: 0.10
Nodes (46): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), date(), TestAllocatePayments(), TestCalculateBillingCycle() (+38 more)

### Community 69 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.07
Nodes (4): CreateTransactionResponse, GetPayablesRequest, HealthResponse, UpdateLoanResponse

### Community 71 - "spring"
Cohesion: 0.06
Nodes (30): enabled, name, auth0, domain, management, port, finankal, rate-limit (+22 more)

### Community 76 - "Statements API Stub"
Cohesion: 0.12
Nodes (16): columnOf(), COLUMNS, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode, moneyFlowGraph() (+8 more)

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
Nodes (10): CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto (+2 more)

### Community 98 - "service_test.go"
Cohesion: 0.26
Nodes (10): Principal(), datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules() (+2 more)

### Community 99 - "TransactionDrawer.svelte"
Cohesion: 0.13
Nodes (14): amount, busy, close(), closed(), detail, dialog, docked, editing (+6 more)

### Community 100 - "ForecastCharts.svelte"
Cohesion: 0.10
Nodes (15): svelte@^5.56.1, Flow, { history = [], gains = [], weeklyGains = [], dailyGains = [] }, period, PERIODS, Point, { title, description, children }, account (+7 more)

### Community 101 - "credit/service_integration_test.go"
Cohesion: 0.31
Nodes (14): amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure(), TestCreditLimitIsEnforced() (+6 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.12
Nodes (11): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed (+3 more)

### Community 104 - "finance.pb.go"
Cohesion: 0.09
Nodes (4): file_finance_proto_init(), GetBalanceResponse, RecordCreditCardTransactionResponse, init()

### Community 106 - "RateLimiter"
Cohesion: 0.20
Nodes (4): RateLimiter, Window, MutableClock, RateLimiterTest

### Community 107 - "NetWorthChart.svelte"
Cohesion: 0.17
Nodes (12): area, compact, coords, { daily = [], weekly = [], monthly = [] }, line, period, PERIODS, Point (+4 more)

### Community 109 - "accounts/+page.svelte"
Cohesion: 0.13
Nodes (13): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, held, lists (+5 more)

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.29
Nodes (4): Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 111 - "settings/+page.server.ts"
Cohesion: 0.29
Nodes (8): deleteAccount(), exportData(), getProfile(), Profile, setStatementName(), GET(), actions, load()

### Community 112 - "context.Context"
Cohesion: 0.05
Nodes (11): seedRPCs(), parseAmount(), parseID(), toStatus(), UnimplementedFinanceEngineServer, GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient (+3 more)

### Community 117 - "dateCardPlans"
Cohesion: 0.38
Nodes (5): billedInstallments(), dateCardPlans(), payInstallments(), TestBilledInstallments(), billedInstallment

### Community 131 - "MariScreenshotParser"
Cohesion: 0.26
Nodes (4): Key, MariScreenshotParser, Partial, MariScreenshotParserTest

### Community 139 - "vite.config.ts"
Cohesion: 0.29
Nodes (6): @sveltejs/adapter-auto@^7.0.1, @tailwindcss/vite@^4.3.0, vite@^8.0.16, @sveltejs/adapter-auto, @tailwindcss/vite, vite

### Community 155 - "UpdateInstallmentsRequest"
Cohesion: 0.09
Nodes (3): UpdateInstallmentsRequest, UpdateInstallmentsResponse, Installment

## Knowledge Gaps
- **25 isolated node(s):** `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO`, `BPI` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 992 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **70 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Payable` connect `Pay Statement RPC` to `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **What connects `ALREADY_IMPORTED`, `FAILED`, `IMPORTED` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Bank` be split into smaller, more focused modules?**
  _Cohesion score 0.08994708994708994 - nodes in this community are weakly interconnected._
- **Why does `CreateCreditCardRequest` connect `CreateCreditCardRequest` to `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `finance.pb.go`, `context.Context`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `context.Context` be split into smaller, more focused modules?**
  _Cohesion score 0.04694132334581773 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementRequest` connect `ImportBankStatementRequest` to `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `finance.pb.go`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `file_finance_proto_rawDescGZIP`, `file_finance_proto_rawDescGZIP`, `google.golang.org/protobuf/runtime/protoimpl.SizeCache`?**
  _High betweenness centrality (0.008) - this node is a cross-community bridge._
- **Should `users/service_integration_test.go` be split into smaller, more focused modules?**
  _Cohesion score 0.10175763182238667 - nodes in this community are weakly interconnected._