This directory contains the [configuration](postgresql-connector-config.json) for the Debezium
Connector in order to capture from Quarkus' PostgreSQL database.

There is also a small [script](init/init-connector.sh) to initialize the connector which is run
in the compose file at the root of the deployment directory (hence the associated Dockerfile).

Detailed explanation of the properties can be found in the documentation for
the [Outbox Router SMT](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html).
and
the [general documentation](https://debezium.io/documentation/reference/stable/connectors/postgresql.html#postgresql-events)
for configuring the connector with PostgreSQL


