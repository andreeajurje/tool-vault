#!/bin/sh
# Creates a database and a user for each service. PostgreSQL runs this only once, when its volume is
# empty.
set -eu

psql -v ON_ERROR_STOP=1 -v password="$INVENTORY_DB_PASSWORD" --username postgres <<'SQL'
CREATE USER inventory PASSWORD :'password';
CREATE DATABASE inventory OWNER inventory;
REVOKE CONNECT ON DATABASE inventory FROM PUBLIC;
SQL
