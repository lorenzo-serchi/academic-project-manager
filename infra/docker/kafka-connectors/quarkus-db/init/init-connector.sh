#!/bin/sh

#
# SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
# SPDX-License-Identifier: MIT
#

export PGPASSWORD="${QUARKUS_DB_PASSWORD}"
until psql \
-h quarkus-db \
-U "${QUARKUS_DB_USER}" \
-d "${QUARKUS_DB_NAME}" \
-c "SELECT EXISTS (SELECT FROM information_schema.tables WHERE table_name='${QUARKUS_DB_OUTBOX_TABLE_NAME}');" \
| sed -n '3p' | grep -q 't'; do
    echo "[INIT-CONNECTOR] Waiting for '${QUARKUS_DB_OUTBOX_TABLE_NAME}' table to be created."
    sleep 2
done
echo "[INIT-CONNECTOR] Found '${QUARKUS_DB_OUTBOX_TABLE_NAME}' table in ${QUARKUS_DB_NAME}."

# Disclaimer: the connector is set up to use the Quarkus DB's superuser. In production, a separate
# user with minimal privileges (replication + login) should be created.
# (see: https://debezium.io/documentation/reference/stable/connectors/postgresql.html#postgresql-permissions)
echo '[INIT-CONNECTOR] Initializing Kafka connector.'
curl \
-X POST \
-H 'Content-Type: application/json' \
--data @/postgresql-connector-config.json \
http://kafka-connect:8083/connectors
