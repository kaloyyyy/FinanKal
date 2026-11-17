# Graph Report - FinanKal  (2026-11-11)

## Corpus Check
- 173 files · ~98,554 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: (none) 5, .iml 2, .http 1)

## Summary
- 2346 nodes · 5794 edges · 112 communities (60 shown, 52 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 353 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a12e8666`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Go Engine Wiring
- gRPC Server Stubs
- gRPC Client Interfaces
- Docker Compose Services
- TransactionResponse
- time.Time
- Ledger Entries RPC
- Credit Statement RPC
- User Accounts RPC
- google.golang.org/protobuf/reflect/protoreflect.Message
- Server
- Cache Invalidation Keys
- Spring User Transactions
- Credit Statement Repository
- Spring DTO Mappers
- CreateCreditCardRequestDto
- UI Dev Dependencies
- Create Credit Card RPC
- Spring Account Ledger Controllers
- Spring Transaction Requests
- Health Check RPC
- Pay Statement RPC
- Spring Credit Card API
- LedgerTable.svelte
- Get Transaction RPC
- Record Card Transaction RPC
- Billing Cycle Calculation
- User Transactions RPC
- Account Balance RPC
- Create Credit Card DTOs
- .Import
- Database Schema
- Account Summary RPC
- Create Transaction RPC
- CreateInstallmentsRequest
- SetPaikotLinkRequest
- TypeScript Config
- Protobuf Generated Init
- InstallmentDialog.svelte
- lombok.Data
- Recent Transaction Message
- LoanDetails
- Global Exception Handling
- accounts.ts
- MetricCard.svelte
- Credit Entry Repository
- UI Transactions API
- Spring Transaction Service
- SvelteKit Build Tooling
- UI npm Scripts
- Dashboard Summary Cards
- google.golang.org/protobuf/reflect/protoreflect.Message
- UI Accounts Loaders
- Create Transaction Entry Message
- Transaction Detail Page
- google.golang.org/protobuf/runtime/protoimpl.MessageState
- Account DTO Mapping
- Spring App Config
- BankStatementParserTest.java
- Spring Boot Entrypoint
- Dashboard Page Loader
- Docker gRPC Config
- Local gRPC Config
- Recent Transactions Query
- Prettier Config
- UI Static Docs
- Account Type Badge
- UI Transaction Types
- Accounts List Page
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
- CreditCardMapper
- com.finankal:api-spring
- com.finankal:finankal
- github.com/kaloy/finankal/engine-go
- accounts.ts
- GetUserTransactionsRequest
- ImportBankStatementRequest
- ImportBankStatementResponse
- PayCreditCardStatementResponse
- PayCreditCardStatementRequest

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
10. `ImportBankStatementRequest` - 30 edges

## Surprising Connections (you probably didn't know these)
- `REST to gRPC Request Data Flow` --references--> `Go Engine Service (engine-go)`  [EXTRACTED]
  api-spring/OPENAPI.md → README.md
- `payWindow()` --calls--> `formatDate()`  [EXTRACTED]
  finankal-ui/src/lib/components/dashboard/PaikotCard.svelte → finankal-ui/src/lib/utils/date.ts
- `month()` --calls--> `formatMonth()`  [EXTRACTED]
  finankal-ui/src/lib/components/dashboard/PayablesCard.svelte → finankal-ui/src/lib/utils/date.ts
- `TestAllocatePayments()` --calls--> `AllocatePayments()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/bills.go
- `TestCalculateBillingCycle()` --calls--> `CalculateBillingCycle()`  [INFERRED]
  engine-go/internal/credit/billing_test.go → engine-go/internal/credit/billing.go

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Controllers Implementing Generated ApiApi** — api_spring_openapi_accountcontroller, api_spring_openapi_transactioncontroller, api_spring_openapi_ledgerentrycontroller, api_spring_openapi_apiapi [EXTRACTED 1.00]
- **Modules Feeding the Cash Forecast** — readme_salary_scheduler, readme_people_debt_module, readme_shared_expenses_module, readme_forecast_engine [EXTRACTED 1.00]
- **OpenAPI-First Code Generation Workflow** — api_spring_openapi_openapi_yaml, api_spring_openapi_generator_plugin, api_spring_openapi_apiapi, api_spring_openapi_generated_models [EXTRACTED 1.00]

## Communities (112 total, 52 thin omitted)

### Community 0 - "Go Engine Wiring"
Cohesion: 0.05
Nodes (77): clampLimit(), TestClampLimit(), TestRecordCreditCardTransactionRequiresPurchaseDate(), getEnv(), getEnvInt(), NewRedis(), date(), TestAllocatePayments() (+69 more)

### Community 1 - "gRPC Server Stubs"
Cohesion: 0.05
Nodes (30): CreditCardPaymentRequest, fixture, toProtoTransaction(), GetOrLoad(), accountKeys(), deleteKeys(), InvalidateCreditCard(), InvalidateTransaction() (+22 more)

### Community 2 - "gRPC Client Interfaces"
Cohesion: 0.09
Nodes (27): AccountType, accountNamed(), balanceBefore(), better(), counterpart(), deleteOpeningBalances(), existingRows(), insertStatement() (+19 more)

### Community 3 - "Docker Compose Services"
Cohesion: 0.08
Nodes (9): UnimplementedFinanceEngineServer, NewFinanceEngineClient(), RegisterFinanceEngineServer(), GetUserTotalRequest, GetUserTotalResponse, FinanceEngineClient, financeEngineClient, FinanceEngineServer (+1 more)

### Community 5 - "time.Time"
Cohesion: 0.10
Nodes (32): Bill, BillingCycle, CardOwing, CardPayment, CreditCard, CreditCardTransactionRequest, Paikot, PaikotLink (+24 more)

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

### Community 8 - "User Accounts RPC"
Cohesion: 0.07
Nodes (6): CreateInstallmentsRequestDto, Installment, CreateTransactionEntryDto, LoanDetailsDto, MoneyFlowDto, RecentTransactionDto

### Community 10 - "Server"
Cohesion: 0.08
Nodes (19): CardRepository, EntryRepository, loadEnvFromRepoRoot(), main(), NewServer(), NewCardRepository(), scanCard(), NewEntryRepository() (+11 more)

### Community 11 - "Cache Invalidation Keys"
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

### Community 12 - "Spring User Transactions"
Cohesion: 0.13
Nodes (32): _FinanceEngine_ClearUserTransactions_Handler(), _FinanceEngine_CreateCreditCard_Handler(), _FinanceEngine_CreateInstallments_Handler(), _FinanceEngine_CreateTransaction_Handler(), _FinanceEngine_DeleteInstallments_Handler(), _FinanceEngine_DeleteLoan_Handler(), _FinanceEngine_DeleteTransaction_Handler(), _FinanceEngine_GetAccountSummary_Handler() (+24 more)

### Community 13 - "Credit Statement Repository"
Cohesion: 0.08
Nodes (3): UpdateTransactionRequest, UpdateTransactionResponse, TransactionEntry

### Community 14 - "Spring DTO Mappers"
Cohesion: 0.10
Nodes (4): TransactionController, CreateTransactionRequestDto, TransactionMapper, TransactionService

### Community 16 - "UI Dev Dependencies"
Cohesion: 0.13
Nodes (10): StatementImportController, BankStatementDto, StatementImportResultDto, Status, ALREADY_IMPORTED, FAILED, IMPORTED, Parsed (+2 more)

### Community 17 - "Create Credit Card RPC"
Cohesion: 0.08
Nodes (5): UserController, Link, Paikot, PayableDto, UserService

### Community 18 - "Spring Account Ledger Controllers"
Cohesion: 0.09
Nodes (3): GetMoneyFlowsRequest, GetMoneyFlowsResponse, MoneyFlow

### Community 19 - "Spring Transaction Requests"
Cohesion: 0.12
Nodes (3): ColumnTaggingStripper, StatementPdfText, StatementPdfTextTest

### Community 20 - "Health Check RPC"
Cohesion: 0.07
Nodes (4): GetLedgerEntriesRequest, GetLedgerEntriesResponse, Entry, LedgerEntry

### Community 21 - "Pay Statement RPC"
Cohesion: 0.06
Nodes (3): GetPayablesRequest, GetPayablesResponse, Payable

### Community 22 - "Spring Credit Card API"
Cohesion: 0.13
Nodes (7): AccountController, LedgerEntryController, AccountDto, AccountMapper, AccountService, CreditCardService, LedgerEntryService

### Community 23 - "LedgerTable.svelte"
Cohesion: 0.17
Nodes (20): byStatement, calendarMonthKey(), {entries, billingDay, statementShift}, manilaDateParts(), Month, months, newestFirst(), oldestFirst() (+12 more)

### Community 24 - "Get Transaction RPC"
Cohesion: 0.12
Nodes (25): AccountController, ApiApi Generated Interface, build-helper-maven-plugin, Generated Model Classes (com.finankal.api.generated.model), openapi-generator-maven-plugin, LedgerEntryController, openapi.yaml Specification, FinanKal REST API - OpenAPI-First Approach (+17 more)

### Community 29 - "Create Credit Card DTOs"
Cohesion: 0.10
Nodes (26): dependencies, axios@^1.19.0, chart.js@^4.5.1, class-variance-authority@^0.7.1, clsx@^2.1.1, dayjs@^1.11.21, decimal.js@^10.6.0, lucide-svelte@^1.0.1 (+18 more)

### Community 30 - ".Import"
Cohesion: 0.27
Nodes (7): ensureAccount(), last4(), validate(), Installment, validateInstallments(), Import, Imported

### Community 31 - "Database Schema"
Cohesion: 0.11
Nodes (3): LedgerRepository, Entry, EntryType

### Community 33 - "Create Transaction RPC"
Cohesion: 0.07
Nodes (4): CreateCreditCardRequest, CreateCreditCardResponse, UpdateInstallmentsRequest, UpdateInstallmentsResponse

### Community 36 - "TypeScript Config"
Cohesion: 0.09
Nodes (23): devDependencies, prettier@^3.8.3, prettier-plugin-svelte@^4.1.0, prettier-plugin-tailwindcss@^0.8.0, svelte-check@^4.6.0, @sveltejs/vite-plugin-svelte@^7.1.2, tailwindcss@^4.3.0, @tailwindcss/container-queries@^0.1.1 (+15 more)

### Community 38 - "InstallmentDialog.svelte"
Cohesion: 0.05
Nodes (45): { accountName, payFrom, defaultPayFromId, defaultDisbursedAccountId, feeAccounts, isLoan, disbursementAlreadyRecorded, installmentKind, statementDay, statementShift, error }, addMonths(), calculateMaya(), calculateUnionBank(), count, customName, disbursedAccountId, disbursedAmount (+37 more)

### Community 39 - "lombok.Data"
Cohesion: 0.12
Nodes (5): LedgerEntryDto, PayCreditCardStatementRequestDto, PayCreditCardStatementResponseDto, TransactionDto, TransactionPageDto

### Community 41 - "LoanDetails"
Cohesion: 0.17
Nodes (5): TestToStatus(), TestToStatusHidesUnexpectedErrors(), toStatus(), GetLoanRequest, LogPgError()

### Community 43 - "accounts.ts"
Cohesion: 0.08
Nodes (36): @sveltejs/kit@^2.63.0, getUserAccounts(), getMoneyFlows(), clearUserTransactions(), createTransaction(), deleteTransaction(), getRecentTransactions(), getTransaction() (+28 more)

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

### Community 50 - "Dashboard Summary Cards"
Cohesion: 0.13
Nodes (15): add(), bank, canImport, { data, form }, dragging, fileError, files, imported (+7 more)

### Community 54 - "Transaction Detail Page"
Cohesion: 0.13
Nodes (9): collectOccurrences(), scanOccurrence(), scanSchedule(), datesInWindow(), generateDates(), generateMonthlyDates(), ScheduledTransaction, ScheduledTransactionOccurrence (+1 more)

### Community 55 - "google.golang.org/protobuf/runtime/protoimpl.MessageState"
Cohesion: 0.15
Nodes (3): parseID(), DeleteInstallmentsRequest, DeleteInstallmentsResponse

### Community 56 - "Account DTO Mapping"
Cohesion: 0.12
Nodes (14): positionTiles(), slicesByAccount(), accounts, barTotal, { data }, groups, HELD, HIDDEN (+6 more)

### Community 57 - "Spring App Config"
Cohesion: 0.05
Nodes (24): Favicon (Svelte logo SVG), Svelte Logo, { deadlines, isLoan = false, isCard = false, isMayaLoan = false, payFrom = [], error = "" }, next, paying, plans, today, total (+16 more)

### Community 61 - "Spring Boot Entrypoint"
Cohesion: 0.21
Nodes (7): Amount, BankStatementParser, CardSummary, Dated, DateFormat, Row, YearRule

### Community 62 - "Dashboard Page Loader"
Cohesion: 0.13
Nodes (13): gitignorePath, eslint@^10.4.1, eslint-config-prettier@^10.1.8, @eslint/js@^10.0.1, eslint-plugin-svelte@^3.19.0, globals@^17.6.0, typescript-eslint@^8.60.1, eslint (+5 more)

### Community 63 - "Docker gRPC Config"
Cohesion: 0.15
Nodes (14): accountsById, amountTone, clearing, { data, form }, dayKey(), dayLabel(), days, describe() (+6 more)

### Community 64 - "Local gRPC Config"
Cohesion: 0.25
Nodes (4): CreditCardStatement, StatementRepository, StatementStatus, scanStatement()

### Community 65 - "Recent Transactions Query"
Cohesion: 0.14
Nodes (13): compilerOptions, allowJs, checkJs, esModuleInterop, forceConsistentCasingInFileNames, moduleResolution, resolveJsonModule, rewriteRelativeImportExtensions (+5 more)

### Community 66 - "Prettier Config"
Cohesion: 0.29
Nodes (4): Installment, Loan, LoanDisclosureParser, LoanDisclosureParserTest

### Community 67 - "UI Static Docs"
Cohesion: 0.09
Nodes (3): file_finance_proto_init(), init(), StatementRow

### Community 68 - "Account Type Badge"
Cohesion: 0.12
Nodes (20): badge, Icon, MONEY, { name, type }, tint, active, cardStep(), go() (+12 more)

### Community 69 - "UI Transaction Types"
Cohesion: 0.15
Nodes (9): Bank, BDO, BPI, GCASH, GOTYME, MARIBANK, MAYA, UNIONBANK (+1 more)

### Community 71 - "SvelteKit App Types"
Cohesion: 0.18
Nodes (10): name, port, grpc, client, max-file-size, max-request-size, multipart, spring (+2 more)

### Community 74 - "PayablesCard.svelte"
Cohesion: 0.07
Nodes (28): colors, { type }, { accounts = [] }, icons, visible, { tile, large = false }, cards, debts (+20 more)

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

### Community 91 - "CreditCardMapper"
Cohesion: 0.14
Nodes (5): CreditCardController, CreditCardStatementDto, RecordCreditCardTransactionRequestDto, RecordCreditCardTransactionResponseDto, CreditCardMapper

### Community 106 - "accounts.ts"
Cohesion: 0.17
Nodes (19): deleteLoan(), getAccount(), getAccountBalance(), getLedgerEntries(), getLoanDetails(), LoanDetails, updateLoanDetails(), api() (+11 more)

### Community 110 - "PayCreditCardStatementResponse"
Cohesion: 0.19
Nodes (3): parseAmount(), parseOptionalAmount(), PayCreditCardStatementResponse

## Knowledge Gaps
- **24 isolated node(s):** `ALREADY_IMPORTED`, `FAILED`, `IMPORTED`, `./.svelte-kit/tsconfig.json`, `BDO` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 799 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `fixture` connect `Go Engine Wiring` to `gRPC Server Stubs`, `gRPC Client Interfaces`, `Server`, `Spring User Transactions`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **What connects `ALREADY_IMPORTED`, `FAILED`, `IMPORTED` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Go Engine Wiring` be split into smaller, more focused modules?**
  _Cohesion score 0.05228758169934641 - nodes in this community are weakly interconnected._
- **Why does `file_finance_proto_rawDescGZIP()` connect `google.golang.org/protobuf/reflect/protoreflect.Message` to `Docker Compose Services`, `TransactionResponse`, `Credit Statement Repository`, `Spring Account Ledger Controllers`, `Health Check RPC`, `Pay Statement RPC`, `Record Card Transaction RPC`, `Billing Cycle Calculation`, `Account Balance RPC`, `Account Summary RPC`, `Create Transaction RPC`, `CreateInstallmentsRequest`, `SetPaikotLinkRequest`, `Protobuf Generated Init`, `Recent Transaction Message`, `LoanDetails`, `Global Exception Handling`, `UI Transactions API`, `Spring Transaction Service`, `SvelteKit Build Tooling`, `UI npm Scripts`, `google.golang.org/protobuf/reflect/protoreflect.Message`, `google.golang.org/protobuf/runtime/protoimpl.MessageState`, `UI Static Docs`, `Test Data SQL`, `file_finance_proto_rawDescGZIP`, `PayInstallmentRequest`, `google.golang.org/protobuf/runtime/protoimpl.UnknownFields`, `GetUserTransactionsRequest`, `ImportBankStatementResponse`, `PayCreditCardStatementResponse`, `PayCreditCardStatementRequest`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **Should `gRPC Server Stubs` be split into smaller, more focused modules?**
  _Cohesion score 0.047619047619047616 - nodes in this community are weakly interconnected._
- **Why does `TransactionResponse` connect `TransactionResponse` to `gRPC Server Stubs`, `UI Static Docs`, `GetUserTransactionsRequest`, `Health Check RPC`, `Create Transaction Entry Message`, `UI Accounts Loaders`, `Billing Cycle Calculation`?**
  _High betweenness centrality (0.015) - this node is a cross-community bridge._
- **Should `gRPC Client Interfaces` be split into smaller, more focused modules?**
  _Cohesion score 0.08974358974358974 - nodes in this community are weakly interconnected._