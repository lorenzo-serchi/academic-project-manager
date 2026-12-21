<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager (backend)

This directory contains the code to provide the API for the project management application.

## Architecture Overview

The design and implementation takes inspiration from Hexagonal, Clean Architecture, and elements
of DDD to implement a maintainable system. It is built with adherence as much as possible to
the [Jakarta EE](https://jakarta.ee/) and [MicroProfile](https://microprofile.io/) specifications
(whenever this is violated, it is noted).

The application exposes a RESTful API that supports cursor-based pagination, protected via OIDC.
Although it may more aptly be termed a
[non-hypermedia API](https://htmx.org/essays/hypermedia-apis-vs-data-apis/), most of the endpoints
feature nonetheless an application-specific 'capabilities' object to reduce duplicated logic between
the frontend and backend.
The API also features [Problem Details](https://www.rfc-editor.org/rfc/rfc9457.html) to achieve a
more diagnosable API, supported by the
[Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1)
specification, the use of Message Bundles (for i18n), and domain exceptions.
To reduce over-fetching of data, most endpoints also allow the client to specify which additional
optional fields to include in the returned representations.

The runtime framework is [Quarkus](https://quarkus.io/about). It follows the main specifications
of the standards listed, and features optimizations and features specifically for cloud-native
environments. This is backed by a PostgreSQL database for persistence.

[Kafka](https://kafka.apache.org/) is used as a message-broker, alongside
[Debezium](https://debezium.io/) for [transactional events](#transactional-outbox).

[Keycloak](https://www.keycloak.org/) is used for authentication through OIDC.

### Project Structure

In accordance with principles of Clean Architecture, DDD, and Ports and Adapters Architecture, the
project is organized around three main packages (duplicated in two main ones: 'core' and 'common'):

- **adapters**: some of which are:
    - **rest**:
      includes [Jakarta RESTful Webservices](https://jakarta.ee/specifications/restful-ws/4.0/jakarta-restful-ws-spec-4.0)
      endpoints, authorization services, request DTOs annotated
      with [MicroProfile OpenAPI](https://download.eclipse.org/microprofile/microprofile-open-api-4.1/microprofile-openapi-spec-4.1.html)
      and Jakarta Bean Validation annotations, and request mappers (which map request DTOs to
      Commands and Queries interpretable by the Application Layer).
    - **persistence**:
      includes [Jakarta Persistence](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)
      implementations of Repositories (used by the Domain and Application Services), and Query
      Repositories (used by Application Services).
    - **messaging**:
      includes [MicroProfile Reactive Messaging](https://download.eclipse.org/microprofile/microprofile-reactive-messaging-3.0.1/microprofile-reactive-messaging-spec-3.0.1.html)
      Consumers, and utilities to dispatch to the correct Domain Event Subscribers. It implements
      message deduplication through a port implemented by the persistence adapter.
    - ...
- **Application**: contains orchestrating application services that receive Commands and Queries,
  delegate to the Domain or the Query Repository, and publish events through a port implemented by
  the messaging adapter (see [transactional outbox](#transactional-outbox)).
- **Domain**: contains Domain Services and the Domain Model which encapsulate all the business logic
  of the app.

In part to support the list endpoints, a variant of
the [Specification Pattern](https://en.wikipedia.org/wiki/Specification_pattern) is employed for
composable and persistence-agnostic filters, adapted using the
[Criteria API](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2#a6925)
and its associated Metamodel for better type-safety.

To reduce the number of unnecessary queries and the N+1 Problem, most relationships are statically
marked as lazy loaded, and repositories provide a way to specify fields to load alongside the
target entities (mapped
to [entity graphs](https://docs.hibernate.org/orm/7.2/userguide/html_single/#fetching-strategies-dynamic-fetching-entity-graph)).
The Query Repositories, on the other hand, intentionally return immutable DTOs.

### Transactional Outbox

This application uses the
[Transactional Outbox Pattern](https://microservices.io/patterns/data/transactional-outbox.html)
to ensure atomicity of aggregate changes with their corresponding event publications.

Implementing such a pattern manually is cumbersome and error-prone. Fortunately, there are existing
solutions. A project built around Kafka is Debezium: it provides Change Data Capture (CDC) for
various databases, and integrates nicely with Quarkus.

In particular, there is
a [Quarkus Extension](https://debezium.io/documentation/reference/stable/integrations/outbox.html)
that persists the events in an Outbox Table with a structure digestible by a corresponding Debezium
CDC Kafka Connector configured with
an [Outbox Event Router SMT](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html),
which in turn publishes the events to Kafka (through CDC).

> ⚠️ Events are (de)serialized using [Jackson](https://github.com/FasterXML/jackson), and have no
> schema versioning. This is fine for now (since there is only one monolith), but eventually a
> better solution should be found.

Configurations and details about the Debezium Connector publishing events sourced from the
PostgreSQL database used by the main Quarkus app can be found
[here](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/infra/dev/kafka-connectors/quarkus-db).

### Notes on Keycloak

Users register and manage their account details through the Keycloak interface. However, to support
the main application, some of these details are duplicated in a partial read model in the Quarkus
app. This is kept aligned thanks to events published to the "User" Kafka topic by a Keycloak event
listener SPI ([implemented here](https://codeberg.org/lorenzosm/keycloak-user-event-listener-spi)).

> ⚠️ Due to the nature of the Keycloak SPIs, events are **non-Atomic** with the underlying changes
> that triggered them.

### Notes on testing

To ensure the architecture choices are enforced, there are tests written
with [ArchUnit](https://www.archunit.org/).

To keep the N+1 Problem under control, [P6Spy](https://github.com/p6spy/p6spy) (a JDBC proxy) is
used to count queries made by
application services during integration tests (inspired by:
[Vlad Mihalcea's article](https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/)).

## Running

There is currently only a development environment with a Docker Compose file.
Staging and production environments on a k8s cluster are currently being worked on.

### Local development environment

Ensure you have:

- JDK 21+ installed and active.
- A Docker engine installed and running.
- Docker Compose (either plugin or standalone).

From
the [development directory](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/infra/dev),
start the services in the Docker Compose file with:

```shell
docker compose up -d --build
```

the --build flag is necessary only the first time (to build an optimized Keycloak image). The
command will start Kafka, Keycloak with its PostgreSQL database, and the PostgreSQL database for
Quarkus. It will also start Kafka Connect, and an
[init](https://github.com/lorenzo-serchi/academic-project-manager/blob/main/infra/dev/kafka-connectors/quarkus-db/init/init-connector.sh)
script that will wait for the [Outbox Table](#transactional-outbox) to exist. For that to succeed,
from the root directory of the backend, start Quarkus with:

```shell
./mvnw quarkus:dev
```

the application should then be running at [localhost:8081](http://localhost:8081). Navigating with
a browser, you'll be greeted by the Quarkus Dev UI, which you can use to view features exposed by
the application.

#### Adding some test data

There is no seeded data at startup. Quarkus runs
the [Flyway migration files](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/app/monolith/src/main/resources/db/migration)
to set the DB schema and enable certain extensions on startup.

To add some data while Quarkus is running, do the following:

- Run
  [user-seeder](https://github.com/lorenzo-serchi/academic-project-manager/blob/main/infra/dev/keycloak/init/seed-users.py)
  to create some users directly in Keycloak (which get also created in the `quarkus-db`).
  This will create five users: alice, ethan (professors), bob, daisy (students), and charlie
  (admin).
  Each user has password equal to their username (see:
  [users.csv](https://github.com/lorenzo-serchi/academic-project-manager/blob/main/infra/dev/keycloak/init/users.csv)).
- In the test directory, follow the instructions in the comment above the seeding method
  in [AppSeeder](https://github.com/lorenzo-serchi/academic-project-manager/blob/main/app/monolith/src/test/java/io/github/lorenzo_serchi/projectmanager/util/testdata/AppSeeder.java).

#### Accessing the API

The [Dev UI](http://localhost:8081/q/dev-ui) includes a
[Swagger UI](http://localhost:8081/q/dev-ui/quarkus-smallrye-openapi/swagger-ui) where you may test
endpoints directly in the browser. If you prefer to use a standalone client, you can also
download the OpenAPI schema
(in [JSON](http://localhost:8081/q/dev-ui/quarkus-smallrye-openapi/schema-json)
or [YAML](http://localhost:8081/q/dev-ui/quarkus-smallrye-openapi/schema-yaml) format) and import it
there.

To perform authenticated requests, you will need to fetch an access token from the running Keycloak
container at [localhost:8080](http://localhost:8080) using the
[Resource  Owner Password Credentials](https://auth0.com/docs/get-started/authentication-and-authorization-flow/resource-owner-password-flow)
grant in the "dev" realm, and using the "postman" client-id. For instance, for charlie (admin), the
following request will return an admin access token:

```shell
curl -X POST "http://localhost:8080/realms/dev/protocol/openid-connect/token" \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data 'grant_type=password' \
  --data 'client_id=postman' \
  --data 'username=charlie' \
  --data 'password=charlie' \
  --header 'Authorization: Bearer'
```

the duration is set to 24 hours, such that you don't have to worry about refreshing it while you're
trying out the application.

> 💡 Make sure to authenticate with the admin user (charlie) to be able to view all the generated
> data.

#### Observability

The Compose file contains a service to start a [kafka-ui](https://github.com/provectus/kafka-ui)
container that you may access at [localhost:8084](http://localhost:802) in a browser. The Web UI
allows you to view summary information of the running Kafka cluster (inclusive of topics).

For the time being, you may view logs of each service by using Docker Compose. For instance, to view
logs of the Kafka connector:

```shell
docker compose logs -f kafka-connect
```

> 💡 A comprehensive observability infrastructure is planned (for staging/production environments)  
> in order to more easily track logs, traces, and metrics.

## TODO

Most of the backend API is relatively stable.

## Notice

This product uses the National Vulnerability Database API ([NVD](https://nvd.nist.gov/)) but is not
endorsed or certified by the NVD.  
