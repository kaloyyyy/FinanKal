# Graph Report - FinanKal  (2026-12-03)

## Corpus Check
- 200 files · ~122,002 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: (none) 6, .iml 2, .http 1)

## Summary
- 2706 nodes · 6601 edges · 181 communities (73 shown, 108 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 419 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `632658c1`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GetAccountSummaryRequest
- github.com/google/uuid.UUID
- gRPC Client Interfaces
- PaikotCard.svelte
- TransactionEntry
- testing.T
- Ledger Entries RPC
- Credit Statement RPC
- Account
- main.go
- GetUserTransactionsRequest
- time.Time
- finance_grpc.pb.go
- TransactionEntry
- Spring DTO Mappers
- credit/service_integration_test.go
- main
- Create Credit Card RPC
- PayablesCard.svelte
- Spring Transaction Requests
- LedgerEntry
- Pay Statement RPC
- UserController.java
- context.Context
- Get Transaction RPC
- User Transactions RPC
- GetCreditCardStatementResponse
- Create Credit Card DTOs
- import/+page.svelte
- accounts/[id]/+page.svelte
- CreateCreditCardRequest
- ImportLoanRequest
- StatementCsvText
- ImportBankStatementRequest
- devDependencies
- SetPaikotLinkRequest
- InstallmentDialog.svelte
- GetMoneyFlowsRequest
- google.golang.org/protobuf/reflect/protoreflect.Message
- UpdateCreditCardRequest
- GetAccountSummaryResponse
- api/accounts.ts
- bigdecimal
- Credit Entry Repository
- Entry
- transactions/+page.svelte
- Server
- CreateCreditCardResponse
- StatementRepository
- CreditCard
- google.golang.org/protobuf/runtime/protoimpl.SizeCache
- finance.pb.go
- ScheduleRepository
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- routes/+page.server.ts
- TransactionEditForm.svelte
- .RecordCreditCardTransaction
- Spring Boot Entrypoint
- Dashboard Page Loader
- GetPayablesResponse
- accounts/[id]/+page.svelte
- Recent Transactions Query
- java.util.regex.Pattern
- accounts/[id]/+page.svelte
- .OpenBills
- ClearUserTransactionsRequest
- SvelteKit App Types
- Kaloy SQL Script
- RecentTransaction
- finance.GetRecentTransactionsRequest
- file_finance_proto_rawDescGZIP
- Statements API Stub
- API Spring Maven Module
- TransactionMapper.java
- Go Module
- PayInstallmentRequest
- com.finankal:finankal
- DeleteLoanRequest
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
- HealthResponse
- TransactionDrawer.svelte
- ImportBankStatementResponse
- StatementImportController.java
- InvalidateCreditCard
- PayCreditCardStatementRequest
- BankStatementSummary
- MayaScreenshotParserTest.java
- GetUserTotalResponse
- accounts/+page.svelte
- Bank
- service_test.go
- interest_test.go
- checkEdit
- file_finance_proto_rawDescGZIP
- MariScreenshotParser
- billing_test.go
- GetLoanRequest
- svelte
- currency.ts
- DeleteTransactionRequest
- entry
- StatementImportController.java
- ImportLoanResponse
- GetUserTotalRequest
- migrate_to_cloud.sh
- ClearUserTransactionsResponse
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- GetPayablesRequest
- .DeleteTransaction
- .GetTransaction
- GetTransactionRequest
- GetUserAccountsRequest
- PayCreditCardStatementResponse
- ListBankStatementsRequest
- MetricCard.svelte
- prettier-plugin-svelte@^4.1.0

## God Nodes (most connected - your core abstractions)
1. `file_finance_proto_rawDescGZIP()` - 74 edges
2. `Server` - 41 edges
3. `FinanceEngineServer` - 36 edges
4. `toStatus()` - 36 edges
5. `financeEngineClient` - 35 edges
6. `FinanceEngineClient` - 35 edges
7. `parseID()` - 34 edges
8. `LedgerRepository` - 33 edges
9. `Line` - 33 edges
10. `setup()` - 33 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `load()` --calls--> `loadNetPositions()`  [EXTRACTED]
  finankal-ui/src/routes/accounts/+page.server.ts → finankal-ui/src/lib/server/netPosition.ts
- `TestValidateEntries()` --calls--> `validateEntries()`  [INFERRED]
  engine-go/internal/ledger/validation_test.go → engine-go/internal/ledger/validation.go
- `TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal()` --calls--> `Charges()`  [INFERRED]
  engine-go/internal/loan/interest_test.go → engine-go/internal/loan/interest.go
- `TestChargesMatchMayaTableWhenPaidOnSchedule()` --calls--> `Charges()`  [INFERRED]
  engine-go/internal/loan/interest_test.go → engine-go/internal/loan/interest.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (181 total, 108 thin omitted)

### Community 1 - "github.com/google/uuid.UUID"
Cohesion: 0.08
Nodes (16): toProtoTransaction(), GetOrLoad(), accountKeys(), userKeys(), AccountBalanceKey(), AccountLedgerEntriesKey(), AccountSummaryKey(), UserAccountsKey() (+8 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.07
Nodes (44): parseOptionalAmount(), AccountType, payInstallments(), alike(), alnum(), balanceBefore(), better(), categoryFor() (+36 more)

### Community 3 - "PaikotCard.svelte"
Cohesion: 0.07
Nodes (22): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], linkable = [], error = "" }, next, paying, plans, today, total (+14 more)

### Community 4 - "TransactionEntry"
Cohesion: 0.05
Nodes (4): CreateTransactionRequest, GetUserTransactionsResponse, RecordCreditCardTransactionRequest, TransactionResponse

### Community 5 - "testing.T"
Cohesion: 0.08
Nodes (41): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), TestToStatus(), TestToStatusHidesUnexpectedErrors(), TestMatchInstallments(), TestLearnedCategoryNeedsAClearMajority(), TestMentionsAccountNumber() (+33 more)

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
Cohesion: 0.18
Nodes (4): validateCardRules(), last4(), kindName(), last4()

### Community 11 - "time.Time"
Cohesion: 0.11
Nodes (38): CreditCardTransactionRequest, Paikot, PaikotLink, UpsertBillTx(), validateAmount(), asked(), Charges(), covered() (+30 more)

### Community 12 - "finance_grpc.pb.go"
Cohesion: 0.09
Nodes (34): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+26 more)

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (5): TransactionController, CreateTransactionRequestDto, TransactionDto, TransactionMapper, TransactionService

### Community 15 - "credit/service_integration_test.go"
Cohesion: 0.30
Nodes (15): fixture, amount(), setup(), TestBalancesAreFreshAfterCardActivity(), TestClearTransactionsKeepsAccounts(), TestConcurrentPaymentsCannotOverpay(), TestConcurrentPurchasesCannotExceedLimit(), TestCreateCreditCardLeavesNoOrphansOnFailure() (+7 more)

### Community 16 - "main"
Cohesion: 0.13
Nodes (15): EntryRepository, loadEnvFromRepoRoot(), main(), getEnv(), getEnvInt(), NewRedis(), NewCardRepository(), NewEntryRepository() (+7 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.06
Nodes (7): GlobalExceptionHandler, UserController, LoanDetailsDto, Link, Paikot, PayableDto, UserService

### Community 18 - "PayablesCard.svelte"
Cohesion: 0.10
Nodes (27): cardPlans, dueNextMonth, dues, forecastPositions, month(), nextInstallments, planDues(), plansReady (+19 more)

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.07
Nodes (4): StatementImageText, ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 22 - "UserController.java"
Cohesion: 0.12
Nodes (5): AccountController, LedgerEntryController, LedgerEntryDto, AccountService, LedgerEntryService

### Community 23 - "context.Context"
Cohesion: 0.10
Nodes (9): CreditCardPaymentRequest, AccountNamedTx(), LedgerRepository, accountNamed(), Entry, EntryType, MoneyFlow, TransactionEntry (+1 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 27 - "User Transactions RPC"
Cohesion: 0.21
Nodes (4): Line, BankStatementParserTest, MariScreenshotParserTest, StatementXlsxTextTest

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 30 - "import/+page.svelte"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 31 - "accounts/[id]/+page.svelte"
Cohesion: 0.10
Nodes (15): area, coords, line, Point, { points = [] }, {
        transactions = []
    }, Props, {
        title,
        value,
        description,
        icon: Icon,
        variant = "default",
        featured = false
    } (+7 more)

### Community 33 - "ImportLoanRequest"
Cohesion: 0.06
Nodes (5): parseDate(), CreateInstallmentsRequest, ImportLoanRequest, UpdateInstallmentsRequest, Installment

### Community 36 - "devDependencies"
Cohesion: 0.09
Nodes (22): devDependencies, prettier@^3.8.3, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/kit@^2.63.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+14 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "GetMoneyFlowsRequest"
Cohesion: 0.09
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 40 - "google.golang.org/protobuf/reflect/protoreflect.Message"
Cohesion: 0.08
Nodes (3): CreateInstallmentsResponse, GetLedgerEntriesRequest, RecordCreditCardTransactionResponse

### Community 43 - "api/accounts.ts"
Cohesion: 0.08
Nodes (40): CardTerms, deleteLoan(), getAccount(), getAccountBalance(), getLoanDetails(), getUserAccounts(), LoanDetails, updateCreditCard() (+32 more)

### Community 44 - "bigdecimal"
Cohesion: 0.06
Nodes (4): CreateInstallmentsRequestDto, Installment, CreditCardTermsDto, MoneyFlowDto

### Community 45 - "Credit Entry Repository"
Cohesion: 0.15
Nodes (17): Bank, BANKS, BankStatement, getBankStatements(), importBankStatements(), StatementImportError, StatementImportResult, formatDate() (+9 more)

### Community 47 - "transactions/+page.svelte"
Cohesion: 0.14
Nodes (15): Transaction, accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days (+7 more)

### Community 48 - "Server"
Cohesion: 0.18
Nodes (7): NewServer(), parseAmount(), parseID(), toStatus(), Service, Principal(), Server

### Community 50 - "StatementRepository"
Cohesion: 0.23
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 51 - "CreditCard"
Cohesion: 0.18
Nodes (13): BillingCycle, CardOwing, CreditCard, CalculateBillingCycle(), CalculateDueDate(), CalculateStartDate(), CalculateStatementDate(), firstOfMonth() (+5 more)

### Community 52 - "google.golang.org/protobuf/runtime/protoimpl.SizeCache"
Cohesion: 0.11
Nodes (3): CreateTransactionResponse, HealthRequest, UpdateInstallmentsResponse

### Community 53 - "finance.pb.go"
Cohesion: 0.11
Nodes (3): file_finance_proto_init(), GetCreditCardStatementRequest, init()

### Community 54 - "ScheduleRepository"
Cohesion: 0.11
Nodes (9): collectOccurrences(), scanOccurrence(), scanSchedule(), Service, NewService(), validateInstallments(), ScheduledTransaction, ScheduledTransactionOccurrence (+1 more)

### Community 55 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.12
Nodes (3): DeleteInstallmentsRequest, DeleteInstallmentsResponse, UpdateLoanResponse

### Community 56 - "routes/+page.server.ts"
Cohesion: 0.32
Nodes (11): getLedgerEntries(), getRecentTransactions(), getUserFinancialSummary(), formatMonth(), actions, lastMonths(), load(), loadNetWorthHistory() (+3 more)

### Community 57 - "TransactionEditForm.svelte"
Cohesion: 0.06
Nodes (26): adding, adjusted, balanced, credits, debits, Draft, draft, fee (+18 more)

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.19
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 64 - "accounts/[id]/+page.svelte"
Cohesion: 0.20
Nodes (15): byStatement, calendarMonthKey(), {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+7 more)

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "java.util.regex.Pattern"
Cohesion: 0.31
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "accounts/[id]/+page.svelte"
Cohesion: 0.09
Nodes (25): badge, Icon, MONEY, { name, type }, tint, lines, bankBackground(), bankBadge() (+17 more)

### Community 68 - ".OpenBills"
Cohesion: 0.26
Nodes (8): Bill, CardPayment, querier, Service, AllocatePayments(), SettleInstallmentsTx(), userBills(), userCardPayments()

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 76 - "Statements API Stub"
Cohesion: 0.13
Nodes (15): columnOf(), COLUMNS, Flow, FlowAccount, fmt(), GAPS, GraphEdge, GraphNode (+7 more)

### Community 77 - "API Spring Maven Module"
Cohesion: 0.22
Nodes (9): scripts, build, check, check:watch, dev, format, lint, prepare (+1 more)

### Community 78 - "TransactionMapper.java"
Cohesion: 0.15
Nodes (3): AccountDto, RecentTransactionDto, AccountMapper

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
Cohesion: 0.07
Nodes (12): CreditCardController, CreateCreditCardRequestDto, CreateCreditCardResponseDto, CreateTransactionEntryDto, CreditCardStatementDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, RecordCreditCardTransactionRequestDto (+4 more)

### Community 100 - "TransactionDrawer.svelte"
Cohesion: 0.08
Nodes (22): svelte@^5.56.1, { history = [], spending = [] }, Point, amount, busy, close(), closed(), detail (+14 more)

### Community 103 - "StatementImportController.java"
Cohesion: 0.17
Nodes (10): StatementImportController, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed, Screenshot (+2 more)

### Community 107 - "InvalidateCreditCard"
Cohesion: 0.17
Nodes (7): CardRepository, deleteKeys(), InvalidateCreditCard(), InvalidateTransaction(), CreditCardKey(), Service, validateCardTerms()

### Community 110 - "MayaScreenshotParserTest.java"
Cohesion: 0.25
Nodes (5): Result, Key, MayaScreenshotParser, Undated, MayaScreenshotParserTest

### Community 116 - "accounts/+page.svelte"
Cohesion: 0.13
Nodes (13): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, held, lists (+5 more)

### Community 117 - "Bank"
Cohesion: 0.14
Nodes (10): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MARIBANK_CARD, MAYA (+2 more)

### Community 118 - "service_test.go"
Cohesion: 0.33
Nodes (9): datesInWindow(), generateDates(), generateMonthlyDates(), day(), TestGenerateDates(), TestGenerateDatesRequiresDayOfMonth(), TestGenerateOccurrencesSkipsInactiveSchedules(), TestPrincipal() (+1 more)

### Community 120 - "interest_test.go"
Cohesion: 0.44
Nodes (9): amounts(), assertCharges(), day(), TestAPaymentBetweenDueDatesPaysInterestSoFarThenPrincipal(), TestChargesMatchMayaTableWhenPaidOnSchedule(), TestFromMayaAppFigures(), TestInterestSoFarIsChargedToday(), TestLeftWithoutInterestAndOnSchedule() (+1 more)

### Community 130 - "file_finance_proto_rawDescGZIP"
Cohesion: 0.09
Nodes (4): file_finance_proto_rawDescGZIP(), DeleteTransactionResponse, UpdateCreditCardResponse, UpdateTransactionResponse

### Community 131 - "MariScreenshotParser"
Cohesion: 0.40
Nodes (3): Key, MariScreenshotParser, Partial

### Community 132 - "billing_test.go"
Cohesion: 0.42
Nodes (8): date(), TestAllocatePayments(), TestCalculateBillingCycle(), TestCalculateDueDateRules(), TestCurrentCycles(), TestNextStatementDateIsThisMonthOrNext(), TestPaikotRoll(), TestStatementDateMovesOffWeekends()

### Community 134 - "svelte"
Cohesion: 0.50
Nodes (3): account, loading, AccountDto

### Community 135 - "currency.ts"
Cohesion: 0.09
Nodes (23): { accounts, current }, groups, colors, { type }, active, picked, { slides }, largest (+15 more)

### Community 149 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.11
Nodes (3): DeleteLoanResponse, GetBalanceRequest, GetBalanceResponse

### Community 178 - "MetricCard.svelte"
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

## Knowledge Gaps
- **26 isolated node(s):** `Service`, `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `BDO` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 900 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **108 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Payable` connect `Pay Statement RPC` to `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `GetPayablesResponse`?**
  _High betweenness centrality (0.014) - this node is a cross-community bridge._
- **What connects `Service`, `ALREADY_IMPORTED`, `FAILED` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `github.com/google/uuid.UUID` be split into smaller, more focused modules?**
  _Cohesion score 0.07557354925775979 - nodes in this community are weakly interconnected._
- **Why does `ImportBankStatementRequest` connect `ImportBankStatementRequest` to `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.06693803708729082 - nodes in this community are weakly interconnected._
- **Why does `LedgerEntry` connect `LedgerEntry` to `google.golang.org/protobuf/runtime/protoimpl.SizeCache`, `finance.pb.go`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`?**
  _High betweenness centrality (0.012) - this node is a cross-community bridge._
- **Should `PaikotCard.svelte` be split into smaller, more focused modules?**
  _Cohesion score 0.07258064516129033 - nodes in this community are weakly interconnected._