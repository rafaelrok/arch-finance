#!/bin/sh
set -eu

psql -v ON_ERROR_STOP=1 -v consent_pass="$CONSENT_DB_PASSWORD" \
  -v investments_pass="$INVESTMENTS_DB_PASSWORD" --username "$POSTGRES_USER" --dbname postgres <<'SQL'
create role arch_consent login password :'consent_pass';
create role arch_investments login password :'investments_pass';
create database consents owner arch_consent;
create database investments owner arch_investments;
revoke connect on database consents from public;
revoke connect on database investments from public;
SQL
