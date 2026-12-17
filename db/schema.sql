create table users
(
    id         uuid                     default gen_random_uuid() not null
        primary key,
    name       varchar(255)                                       not null,
    username   varchar(255)                                       not null
        unique,
    created_at timestamp with time zone default now(),
    -- the user's name as bank statements print it, to recognise transfers between their own accounts
    statement_name varchar(255),
    -- 012_user_login.sql
    auth_subject varchar(255) unique,
    email        varchar(255),
    disabled_at  timestamptz
);

alter table users
    owner to postgres;

create table accounts
(
    id         uuid                     default gen_random_uuid() not null
        primary key,
    user_id    uuid                                               not null
        references users
            on delete cascade,
    name       varchar(255)                                       not null,
    type       varchar(50)                                        not null
        constraint chk_account_type
            check ((type)::text = ANY
                   ((ARRAY ['ASSET'::character varying, 'LIABILITY'::character varying, 'EXPENSE'::character varying, 'INCOME'::character varying, 'EQUITY'::character varying, 'CREDIT_CARD'::character varying, 'CLEARING'::character varying])::text[])),
    created_at timestamp with time zone default now()
);

alter table accounts
    owner to postgres;

create index idx_accounts_user_id
    on accounts (user_id);

create table transactions
(
    id          uuid                     default gen_random_uuid() not null
        primary key,
    description text,
    created_at  timestamp with time zone default now(),
    user_id     uuid                                               not null
        references users
            on delete cascade
);

alter table transactions
    owner to postgres;

create index idx_transactions_user_id
    on transactions (user_id);

create table entries
(
    id             uuid                     default gen_random_uuid() not null
        primary key,
    transaction_id uuid                                               not null
        references transactions
            on delete cascade,
    account_id     uuid                                               not null
        references accounts
            on delete cascade,
    amount         numeric(19, 4)                                     not null,
    type           varchar(10)                                        not null
        constraint entries_type_check
            check ((type)::text = ANY ((ARRAY ['DEBIT'::character varying, 'CREDIT'::character varying])::text[])),
    created_at     timestamp with time zone default now(),
    statement_id   uuid
);

alter table entries
    owner to postgres;

create index idx_entries_account_id
    on entries (account_id);

create index idx_entries_transaction_id
    on entries (transaction_id);

create index idx_entries_account
    on entries (account_id);

create table credit_cards
(
    id                  uuid                                   not null
        primary key
        references accounts
            on delete cascade,
    clearing_account_id uuid                                   not null
        references accounts,
    credit_limit        numeric(18, 2)                         not null
        constraint credit_cards_credit_limit_check
            check (credit_limit >= (0)::numeric),
    billing_day         integer                                not null
        constraint credit_cards_billing_day_check
            check ((billing_day >= 1) AND (billing_day <= 28)),
    payment_due_days    integer                                not null
        constraint credit_cards_payment_due_days_check
            check ((payment_due_days >= 1) AND (payment_due_days <= 28)),
    created_at          timestamp with time zone default now() not null,
    updated_at          timestamp with time zone default now() not null
);

alter table credit_cards
    owner to postgres;

create index idx_credit_cards_clearing_account
    on credit_cards (clearing_account_id);

create table credit_card_statements
(
    id             uuid                     default gen_random_uuid() not null
        primary key,
    credit_card_id uuid                                               not null
        references credit_cards
            on delete cascade,
    start_date     date                                               not null,
    end_date       date                                               not null,
    statement_date date                                               not null,
    due_date       date                                               not null,
    total_amount   numeric(18, 2)           default 0                 not null,
    status         varchar(20)                                        not null,
    created_at     timestamp with time zone default now()             not null,
    updated_at     timestamp with time zone default now()             not null
);

alter table credit_card_statements
    owner to postgres;

create index idx_credit_card_statements_card
    on credit_card_statements (credit_card_id);

create table credit_card_entries
(
    statement_id uuid not null
        references credit_card_statements
            on delete cascade,
    entry_id     uuid not null
        references entries
            on delete cascade,
    primary key (statement_id, entry_id)
);

alter table credit_card_entries
    owner to postgres;

create index idx_credit_card_entries_statement
    on credit_card_entries (statement_id);

create index idx_credit_card_entries_entry
    on credit_card_entries (entry_id);

-- ADR-0001: bank statements as stored records (same as db/migrations/001_bank_statements.sql).
create table bank_statements
(
    id              uuid                     default gen_random_uuid() not null
        primary key,
    account_id      uuid                                               not null
        references accounts
            on delete cascade,
    bank            varchar(20)                                        not null,
    period_start    date                                               not null,
    period_end      date                                               not null,
    opening_balance numeric(19, 4),
    closing_balance numeric(19, 4),
    file_sha256     char(64)                                           not null,
    imported_at     timestamp with time zone default now()             not null,
    constraint bank_statements_period_check
        check (period_end >= period_start),
    constraint bank_statements_file_unique
        unique (account_id, file_sha256),
    constraint bank_statements_period_unique
        unique (account_id, period_start, period_end)
);

alter table bank_statements
    owner to postgres;

create index idx_bank_statements_account
    on bank_statements (account_id, period_start);

alter table transactions
    add column statement_id uuid
        references bank_statements
            on delete cascade,
    add column opening_balance boolean default false not null;

create index idx_transactions_statement_id
    on transactions (statement_id);


-- 002_account_numbers.sql
alter table accounts
    add column account_number varchar(34);

create unique index accounts_user_account_number_unique
    on accounts (user_id, account_number)
    where account_number is not null;

-- 003_card_bills.sql
alter table credit_cards
    add column due_rule varchar(20) default 'DAYS' not null,
    add constraint credit_cards_due_rule_check check (due_rule in ('DAYS', 'DAY_OF_MONTH', 'BUSINESS_DAYS', 'DAYS_SKIP_WEEKEND', 'DAYS_SKIP_HOLIDAY')); -- the last two: 009_due_days_skip_weekend.sql, 014_due_days_skip_holiday.sql

alter table credit_card_statements
    alter column due_date drop not null;

create unique index credit_card_statements_card_date_unique
    on credit_card_statements (credit_card_id, statement_date);

-- 004_statement_shift.sql
alter table credit_cards
    add column statement_shift varchar(25) default 'NEXT_BUSINESS_DAY' not null,
    add constraint credit_cards_statement_shift_check
        check (statement_shift in ('NONE', 'NEXT_BUSINESS_DAY', 'NEAREST_BUSINESS_DAY'));

-- 005_loans.sql
create table loans
(
    account_id   uuid primary key references accounts (id) on delete cascade,
    booked_on    date           not null,
    daily_rate   numeric(10, 8) not null check (daily_rate >= 0),
    principal_on date           not null,
    principal    numeric(19, 4) not null,
    file_sha256  char(64)       not null,
    paid_through date
);

create table loan_charges
(
    transaction_id uuid primary key references transactions (id) on delete cascade,
    account_id     uuid not null references accounts (id) on delete cascade
);

create index loan_charges_account_id
    on loan_charges (account_id);

-- 010_category_rules.sql
create table category_rules
(
    id         uuid default gen_random_uuid() not null primary key,
    account_id uuid                           not null references accounts on delete cascade,
    pattern    varchar(100)                   not null check (pattern ~ '^[a-z0-9]+$'),
    constraint category_rules_unique unique (account_id, pattern)
);

-- Scheduled transactions (installment plans, recurring dues) and their occurrences.
create table scheduled_transactions
(
    id                     uuid                     default gen_random_uuid() not null
        primary key,
    user_id                uuid                                               not null
        references users
            on delete cascade,
    name                   varchar(255)                                       not null,
    schedule_type          varchar(30)                                        not null,
    transaction_type       varchar(30)                                        not null
        constraint chk_scheduled_transaction_type
            check (transaction_type in ('INCOME', 'EXPENSE', 'TRANSFER')),
    amount                 numeric(19, 4),
    source_account_id      uuid
        references accounts,
    destination_account_id uuid
        references accounts,
    category_account_id    uuid
        references accounts,
    start_date             date                                               not null,
    end_date               date,
    frequency              varchar(30)                                        not null
        constraint chk_scheduled_transaction_frequency
            check (frequency in ('ONCE', 'DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY')),
    day_of_month           integer
        constraint chk_scheduled_transaction_day
            check (day_of_month between 1 and 31),
    active                 boolean                  default true              not null,
    created_at             timestamp with time zone default now()             not null,
    updated_at             timestamp with time zone default now()             not null,
    amount_type            varchar(20)              default 'FIXED'           not null
        constraint chk_scheduled_transaction_amount_type
            check (amount_type in ('FIXED', 'VARIABLE')),
    -- 008_schedule_monthly_rate.sql
    monthly_rate           numeric(10, 8)           default 0                 not null
        constraint scheduled_transactions_monthly_rate_check
            check (monthly_rate >= 0),
    constraint chk_scheduled_transaction_dates
        check (end_date is null or end_date >= start_date)
);

alter table scheduled_transactions
    owner to postgres;

create table scheduled_transaction_occurrences
(
    id                       uuid                     default gen_random_uuid() not null
        primary key,
    scheduled_transaction_id uuid                                               not null
        references scheduled_transactions
            on delete cascade,
    transaction_id           uuid
        references transactions,
    scheduled_date           date                                               not null,
    installment_number       integer,
    amount                   numeric(19, 4)
        constraint chk_scheduled_transaction_occurrence_amount
            check (amount >= 0),
    status                   varchar(30)              default 'PENDING'         not null
        constraint chk_scheduled_transaction_occurrence_status -- 006_scheduled_occurrence_status.sql
            check (status in ('PENDING', 'GENERATED', 'COMPLETED', 'SKIPPED', 'FAILED')),
    created_at               timestamp with time zone default now()             not null,
    unique (scheduled_transaction_id, scheduled_date)
);

alter table scheduled_transaction_occurrences
    owner to postgres;

create index idx_scheduled_transactions_user_id
    on scheduled_transactions (user_id);

-- 007_paikot_links.sql
create table paikot_links
(
    account_id  uuid primary key references accounts (id) on delete cascade,
    card_id     uuid          not null references credit_cards (id) on delete cascade,
    fee_percent numeric(6, 3) not null default 0 check (fee_percent between 0 and 100),
    check (account_id <> card_id)
);

-- 013_row_level_security.sql
-- Row-level security: the engine connects as finankal_app, and every table only shows the rows of the user
-- named in app.user_id (set per connection by the engine). No user set means no rows. Safe to re-run.
-- Set the role's password separately: ALTER ROLE finankal_app PASSWORD '...'.

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'finankal_app') THEN
        CREATE ROLE finankal_app LOGIN;
    END IF;
END $$;

GRANT USAGE ON SCHEMA public TO finankal_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO finankal_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO finankal_app;

CREATE OR REPLACE FUNCTION app_user_id() RETURNS uuid
    LANGUAGE sql STABLE
AS $$ SELECT NULLIF(current_setting('app.user_id', true), '')::uuid $$;

-- The engine finds or creates the signed-in user before it knows who they are, so this runs as its owner and is
-- the only way the engine role can insert into users. FORCE row-level security applies to table owners too, so the
-- function only works if its owner is a superuser or has BYPASSRLS; the check below enforces that.
CREATE OR REPLACE FUNCTION resolve_user(p_subject text, p_email text, p_name text)
RETURNS TABLE (user_id uuid, disabled boolean) LANGUAGE sql SECURITY DEFINER SET search_path = public, pg_temp AS $$
  INSERT INTO users (name, username, auth_subject, email)
  VALUES (COALESCE(NULLIF(p_name, ''), NULLIF(p_email, ''), p_subject), p_subject, p_subject, NULLIF(p_email, ''))
  ON CONFLICT DO NOTHING;
  SELECT id, disabled_at IS NOT NULL FROM users WHERE auth_subject = p_subject;
$$;
REVOKE ALL ON FUNCTION resolve_user(text, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION resolve_user(text, text, text) TO finankal_app;

DO $$
DECLARE
    fn_owner text;
BEGIN
    SELECT r.rolname INTO fn_owner
    FROM pg_proc p JOIN pg_roles r ON r.oid = p.proowner
    WHERE p.oid = 'resolve_user(text, text, text)'::regprocedure AND NOT (r.rolsuper OR r.rolbypassrls);
    IF fn_owner IS NOT NULL THEN
        RAISE EXCEPTION 'resolve_user is owned by %, which is neither a superuser nor BYPASSRLS, so row-level security would block it; run ALTER FUNCTION resolve_user(text, text, text) OWNER TO <a superuser or BYPASSRLS role>', fn_owner;
    END IF;
END $$;

-- One policy per table. Rows without their own user_id follow the parent rows the user can already see.
DO $$
DECLARE
    t record;
BEGIN
    FOR t IN SELECT * FROM (VALUES
        ('users',                  'id = app_user_id()'),
        ('accounts',               'user_id = app_user_id()'),
        ('transactions',           'user_id = app_user_id()'),
        ('scheduled_transactions', 'user_id = app_user_id()'),
        ('credit_cards',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = credit_cards.id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = clearing_account_id)'),
        ('credit_card_statements', 'EXISTS (SELECT 1 FROM credit_cards c WHERE c.id = credit_card_id)'),
        ('credit_card_entries',    'EXISTS (SELECT 1 FROM credit_card_statements s WHERE s.id = statement_id)'),
        ('bank_statements',        'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('loans',                  'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('loan_charges',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('category_rules',         'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('paikot_links',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = card_id)'),
        ('entries',                'EXISTS (SELECT 1 FROM transactions t WHERE t.id = transaction_id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('scheduled_transaction_occurrences', 'EXISTS (SELECT 1 FROM scheduled_transactions s WHERE s.id = scheduled_transaction_id)')
    ) AS v(tbl, p)
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', t.tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', t.tbl);
        EXECUTE format('DROP POLICY IF EXISTS owner ON %I', t.tbl);
        EXECUTE format('CREATE POLICY owner ON %I FOR ALL USING (%s) WITH CHECK (%s)', t.tbl, t.p, t.p);
    END LOOP;
END $$;

-- A table added later without a policy must fail this migration, not silently stay open.
DO $$
DECLARE
    missing text;
BEGIN
    SELECT string_agg(c.relname, ', ') INTO missing
    FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE n.nspname = 'public' AND c.relkind = 'r' AND (NOT c.relrowsecurity OR NOT c.relforcerowsecurity);
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'tables without forced row-level security: %', missing;
    END IF;
END $$;

