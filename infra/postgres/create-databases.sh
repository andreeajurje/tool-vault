#!/bin/sh
# Creates a database and a user for each service. PostgreSQL runs this by itself only when its volume is
# empty. Running it again is safe: it adds the databases that are missing and keeps the others. The main
# README explains when to do that.
set -eu

create_database() {
  psql -v ON_ERROR_STOP=1 -v name="$1" -v password="$2" --username postgres <<'SQL'
SELECT format('CREATE USER %I', :'name')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = :'name') \gexec
ALTER USER :"name" PASSWORD :'password';
SELECT format('CREATE DATABASE %I OWNER %I', :'name', :'name')
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = :'name') \gexec
REVOKE CONNECT ON DATABASE :"name" FROM PUBLIC;
SQL
}

create_database inventory "$INVENTORY_DB_PASSWORD"
create_database catalogue "$CATALOGUE_DB_PASSWORD"
create_database quoting "$QUOTING_DB_PASSWORD"
create_database interventions "$INTERVENTIONS_DB_PASSWORD"
