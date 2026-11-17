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
    ('Food', 'grab'), ('Food', 'foodpanda'),
    ('Shopping', 'shopee'),
    -- Climbing (Climb Central Manila, Good Climbs) and frisbee (Nica Ong, from any wallet)
    ('Leisure', 'climbcentral'), ('Leisure', 'goodclimbs'), ('Leisure', 'nicaong'),
    ('Transportation', 'lrt'), ('Transportation', 'mrt3'), ('Transportation', 'dotr'),
    ('Transportation', 'angkas'), ('Transportation', 'moveit'), ('Transportation', 'beeptm'),
    ('Transportation', 'autosweep'),
    ('Travel', 'cebupacific'), ('Travel', 'cebuair'), ('Travel', 'philippineairl'),
    ('Travel', 'airasia'), ('Travel', 'vietjet'), ('Travel', 'tieza');

INSERT INTO accounts (user_id, name, type)
SELECT DISTINCT 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204'::uuid, w.account, 'EXPENSE'
FROM wanted w
WHERE NOT EXISTS (SELECT 1 FROM accounts a
                  WHERE a.user_id = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204' AND a.type = 'EXPENSE' AND a.name = w.account);

INSERT INTO category_rules (account_id, pattern)
SELECT a.id, w.pattern
FROM wanted w
JOIN accounts a ON a.user_id = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204' AND a.type = 'EXPENSE' AND a.name = w.account
ON CONFLICT DO NOTHING;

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
