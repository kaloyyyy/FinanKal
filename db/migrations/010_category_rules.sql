-- Category rules: an imported money-out row whose description contains the pattern goes into that expense
-- account instead of Outgoing Transfers ("savemore" → Groceries). Patterns are lowercase letters and digits,
-- matched against the description squashed the same way, so "SAVE MORE" and "SaveMore" both match.
BEGIN;

CREATE TABLE IF NOT EXISTS category_rules
(
    id         uuid DEFAULT gen_random_uuid() NOT NULL PRIMARY KEY,
    account_id uuid                           NOT NULL REFERENCES accounts ON DELETE CASCADE,
    pattern    varchar(100)                   NOT NULL CHECK (pattern ~ '^[a-z0-9]+$'),
    CONSTRAINT category_rules_unique UNIQUE (account_id, pattern)
);

COMMIT;
