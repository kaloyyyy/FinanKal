-- Kaloy's spending categories and the rules that fill them (see migrations/010_category_rules.sql).
-- Safe to run again: it adds what's missing, then moves Outgoing Transfers rows that a rule now matches.
--   psql "$DATABASE_URL" -f db/category_rules_kaloy.sql
BEGIN;

CREATE TEMP TABLE wanted (account text, pattern text) ON COMMIT DROP;
INSERT INTO wanted VALUES
    -- Rent (Ricardo Magcalen, via MariBank), water, electricity, internet and mobile load
    ('Utilities', 'magcalen'), ('Utilities', 'manilawater'), ('Utilities', 'meralco'),
    ('Utilities', 'globeathome'), ('Utilities', 'globetelecom'), ('Utilities', 'globeonline'),
    ('Utilities', 'buyload'), ('Utilities', 'topupdata'), ('Utilities', 'loadregular'),
    ('Groceries', 'mercury'), ('Groceries', 'savemore'), ('Groceries', 'puregold'),
    ('Food', '7eleven'), ('Food', 'jollibee'), ('Food', 'mcdo'), ('Food', 'kfc'),
    ('Food', 'grab'), ('Food', 'foodpanda'), ('Food', 'chowking'), ('Food', 'bonchon'), ('Food', 'tongyang'),
    ('Food', 'gadc'),          -- Golden Arches Development Corp.: McDonald's branches ("GADC KATIPUNAN 29")
    ('Food', 'grbgp'),         -- GrabFood merchants ("GRB* GP Baliwag Lechon")
    ('Food', 'to09167175191'), -- GCash transfers to this number pay for food
    ('Shopping', 'shopee'), ('Shopping', 'miniso'), ('Shopping', 'lalamove'),
    -- Climbing (Climb Central Manila, Good Climbs) and frisbee (Nica Ong, from any wallet)
    ('Leisure', 'climbcentral'), ('Leisure', 'goodclimbs'), ('Leisure', 'nicaong'),
    ('Leisure', 'ninajavier'), ('Leisure', 'classpass'),
    -- Payments to Atome go into the Atome card and pay its bills ("Atome Card (Transfer)", "UB… Sent to Atome AUB …")
    ('Atome', 'atomecard'), ('Atome', 'senttoatome'), ('Atome', 'atomepayment'),
    ('Transportation', 'lrt'), ('Transportation', 'mrt3'), ('Transportation', 'dotr'),
    ('Transportation', 'angkas'), ('Transportation', 'moveit'), ('Transportation', 'beeptm'),
    ('Transportation', 'autosweep'),
    ('Travel', 'cebupacific'), ('Travel', 'cebuair'), ('Travel', 'philippineairl'),
    ('Travel', 'airasia'), ('Travel', 'vietjet'), ('Travel', 'tieza');

-- A rule may name an existing card ("Atome"); any other name is a spending account, created when missing.
INSERT INTO accounts (user_id, name, type)
SELECT DISTINCT 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204'::uuid, w.account, 'EXPENSE'
FROM wanted w
WHERE NOT EXISTS (SELECT 1 FROM accounts a
                  WHERE a.user_id = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204' AND a.type IN ('EXPENSE', 'CREDIT_CARD')
                    AND a.name = w.account);

INSERT INTO category_rules (account_id, pattern)
SELECT a.id, w.pattern
FROM wanted w
JOIN accounts a ON a.user_id = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204' AND a.type IN ('EXPENSE', 'CREDIT_CARD')
    AND a.name = w.account
ON CONFLICT DO NOTHING;

-- Atome payments made before its first recorded bill paid bills that aren't in the ledger, so they count as
-- Atome Purchases; on the Atome account they would show as overpaid.
UPDATE entries e
SET account_id = ap.id
FROM transactions t, accounts oa, accounts ap
WHERE t.id = e.transaction_id AND oa.id = e.account_id
  AND oa.user_id = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204' AND oa.type = 'EXPENSE' AND oa.name = 'Outgoing Transfers'
  AND ap.user_id = oa.user_id AND ap.type = 'EXPENSE' AND ap.name = 'Atome Purchases'
  AND e.type = 'DEBIT'
  AND lower(regexp_replace(t.description, '[^[:alnum:]]', '', 'g')) ~ '(atomecard|senttoatome|atomepayment)'
  AND t.created_at < (SELECT min(t2.created_at) FROM entries e2 JOIN transactions t2 ON t2.id = e2.transaction_id
                      JOIN accounts a2 ON a2.id = e2.account_id
                      WHERE a2.user_id = oa.user_id AND a2.type = 'CREDIT_CARD' AND a2.name = 'Atome');

-- Existing spending still on Outgoing Transfers moves to the account of its longest matching pattern,
-- the same rule the engine applies on import.
UPDATE entries e
SET account_id = m.account_id
FROM (SELECT DISTINCT ON (e.id) e.id, r.account_id
      FROM entries e
      JOIN accounts oa ON oa.id = e.account_id
      JOIN transactions t ON t.id = e.transaction_id
      JOIN accounts ra ON ra.user_id = oa.user_id
      JOIN category_rules r ON r.account_id = ra.id
      WHERE oa.type = 'EXPENSE' AND oa.name = 'Outgoing Transfers' AND e.type = 'DEBIT'
        AND lower(regexp_replace(t.description, '[^[:alnum:]]', '', 'g')) LIKE '%' || r.pattern || '%'
      ORDER BY e.id, length(r.pattern) DESC) m
WHERE e.id = m.id;

COMMIT;
