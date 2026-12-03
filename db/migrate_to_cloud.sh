#!/usr/bin/env bash
# Copies the local Docker Postgres into an empty cloud database, then compares row counts.
# Put CLOUD_DATABASE_URL='postgresql://...?sslmode=require' in cloud.env (gitignored) at the repo root.
# Stop the app first so nothing is written during the copy. The local database is only read.
# Afterwards run db/migrations/013_row_level_security.sql on the cloud database: --no-privileges drops the
# finankal_app grants, and the role itself and its password must exist there before the engine can connect.
set -euo pipefail
cd "$(dirname "$0")/.."
. ./cloud.env
: "${CLOUD_DATABASE_URL:?missing in cloud.env}"
CLOUD_DATABASE_URL=${CLOUD_DATABASE_URL%$'\r'}

local_db() { docker exec finance_postgres "$@"; }

# the dump holds financial data: keep it private and outside the repo
umask 077
mkdir -p "$HOME/finankal-backups"
dump="$HOME/finankal-backups/finankal-$(date +%Y%m%d-%H%M%S).sql"
local_db pg_dump -U postgres -d finankal --no-owner --no-privileges >"$dump"
echo "Dump saved: $dump"

# one transaction: if anything fails (e.g. tables already exist), the cloud database is left unchanged
psql "$CLOUD_DATABASE_URL" -q -v ON_ERROR_STOP=1 --single-transaction -f "$dump" >/dev/null

counts="select table_name, (xpath('/row/c/text()', query_to_xml(format('select count(*) c from public.%I', table_name), false, true, '')))[1]::text
from information_schema.tables where table_schema = 'public' and table_type = 'BASE TABLE' order by table_name"
before=$(local_db psql -U postgres -d finankal -At -c "$counts")
after=$(psql "$CLOUD_DATABASE_URL" -At -c "$counts")
if [ "$before" != "$after" ]; then
  echo "ROW COUNTS DIFFER (< local, > cloud):"
  diff <(echo "$before") <(echo "$after") || true
  exit 1
fi
echo "Row counts match:"
echo "$after"
