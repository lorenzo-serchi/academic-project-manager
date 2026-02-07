<!--
SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager (backend)

This directory contains the code to provide the API for the project management application.

## Architecture Overview

The design and implementation takes inspiration from Hexagonal, Clean Architecture, and elements
of DDD to implement a maintainable system. It is built with adherence as much as possible to
the [Jakarta EE](https://jakarta.ee/) and [MicroProfile](https://microprofile.io/) specifications
(whenever this is violated, it is noted).

The application exposes a RESTful API (more correctly:
a [non-hypermedia API](https://htmx.org/essays/hypermedia-apis-vs-data-apis/)) that
supports cursor-based pagination, protected via OIDC. It
features [Problem Details](https://www.rfc-editor.org/rfc/rfc9457.html) to
enable a more diagnosable API. This is supported by
the [Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1)
specification, and the use of Message Bundles and a rich domain exception handling to provide i18n
in the detail messages.

The runtime framework is [Quarkus](https://quarkus.io/about). It follows the main specifications
of the standards listed, and features optimizations and features specifically for cloud-native
environments. This is backed by a PostgreSQL database for persistence.

[Kafka](https://kafka.apache.org/) is used as a message-broker, alongside
[Debezium](https://debezium.io/) for [transactional events](#transactional-outbox).

[Keycloak](https://www.keycloak.org/) is used for authentication through OIDC.

### Project Structure

In accordance to principles of Clean Architecture, DDD, and Ports and Adapters Architecture, the
project is organized in three main packages (one core, and one common):

- **adapters**: some of which are:
    - **rest**:
      includes [Jakarta RESTful Webservices](https://jakarta.ee/specifications/restful-ws/4.0/jakarta-restful-ws-spec-4.0)
      endpoints, authorization services, request DTOs annotated
      with [MicroProfile OpenAPI](https://download.eclipse.org/microprofile/microprofile-open-api-4.1/microprofile-openapi-spec-4.1.html)
      and Jakarta Bean Validation annotations, and request mappers (which map request DTOs to
      Commands and Queries interpretable
      by the Application Layer).
    - **persistence**:
      includes [Jakarta Persistence](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)
      implementations of Repositories (used by the Domain) and Query Repositories (used by the
      Application).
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

To support the list endpoints, a variant of
the [Specification Pattern](https://en.wikipedia.org/wiki/Specification_pattern) is employed for
composable and persistence-agnostic filters,
alongside
the [Criteria API](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2#a6925)
to enable dynamic and type-safe queries.

To reduce the number of unnecessary queries and the N+1 Problem, most relationships are statically
marked as lazy loaded, and there are entity-specific, type-safe, selectable loading strategies
that are provided to the Repositories (by Application or Domain services) when loading entities,
and are bound to
[entity graphs](https://docs.hibernate.org/orm/7.2/userguide/html_single/#fetching-strategies-dynamic-fetching-entity-graph)
used to load the entities. The Query Repositories, on the other hand, return immutable DTOs.

### Transactional Outbox

This application uses
the [Transactional Outbox Pattern](https://microservices.io/patterns/data/transactional-outbox.html)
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

> ⚠️ Events are (de)serialized using [Jackson](https://github.com/FasterXML/jackson) and have no
> schema versioning. This is fine
> for now (since there is only one monolith), but eventually a better solution should be found.

Configurations and details for the Debezium Connector for the PostgreSQL database used by Quarkus
can be
found [here](https://codeberg.org/lorenzosm/project-manager/src/branch/main/infra/docker/kafka-connectors/quarkus-db).

### Notes on Keycloak

Users register and handle their account details through the Keycloak interface. However, to support
the main application, some of these details are duplicated in a partial read model in the Quarkus
app. This is kept aligned thanks to events published to the "User" kafka topic by a Keycloak event
listener SPI ([implemented here](https://codeberg.org/lorenzosm/keycloak-user-event-listener-spi)).

> ⚠️ Due to the nature of the Keycloak SPIs, events are **non-atomic** with the underlying changes
> that triggered them.

### Notes on testing

To ensure the architecture choices are enforced, there are tests written
with [ArchUnit](https://www.archunit.org/).

To keep the N+1 Problem under control, [P6Spy](https://github.com/p6spy/p6spy) (a JDBC proxy) is
used to count queries made by application services
during integration tests (inspired
by: [Vlad Mihalcea's article](https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing/)).

For data generation, [Instancio](https://www.instancio.org/)
and [Data Faker](https://www.datafaker.net/) are used, since together they allow to structure test
data in a more reproducible and maintainable way.

## Running

Ensure you have:

- JDK 21+ installed and active.
- A Docker engine installed and running.
- Docker Compose (either plugin or standalone).

From
the [deployment directory](https://codeberg.org/lorenzosm/project-manager/src/branch/main/infra/docker),
start the services in the Docker Compose file with:

```shell
docker compose up -d --build
```

the --build flag is necessary only the first time (to build an optimized Keycloak image). The
command will start Kafka, Keycloak with its PostgreSQL database, and the PostgreSQL database for
Quarkus.
It will also start Kafka Connect, and an
[init](https://codeberg.org/lorenzosm/project-manager/src/branch/main/infra/docker/kafka-connectors/quarkus-db/init/init-connector.sh)
script that will wait for the [Outbox Table](#transactional-outbox) to exist. For that to succeed,
from the root directory of the backend, start Quarkus with:

```shell
./mvnw quarkus:dev
```

the application should then be running at [localhost:8081](http://localhost:8081). Navigating with
a browser, you may then inspect the Dev UI to view features exposed by the application.

## Usage Guide

The [Dev UI](http://localhost:8081/q/dev-ui) includes a
[Swagger UI](http://localhost:8081/q/dev-ui/quarkus-smallrye-openapi/swagger-ui) where you may
test endpoints directly in the browser. If you prefer to use a standalone client, you can also
download the OpenAPI schema and import it there.

### Adding some test data

There is no seeded data at startup. Quarkus runs Hibernate's [hbm2ddl](https://vladmihalcea.com/hibernate-hbm2ddl-auto-schema/) to drop and create the 
schema in PostgreSQL when it starts up. 

To add some data while Quarkus is running, follow the steps **exactly** in this order:

- Change the `schema-mangement` strategy from `drop-and-create` to `update` in 
  [application.yml](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend/src/main/resources/application.yml).
- While focused on the terminal where you started Quarkus dev mode, press 's' to force restart.
- Run 
  [user-seeder](https://codeberg.org/lorenzosm/project-manager/src/branch/main/infra/docker/keycloak/init/seed-users.py)
  to create some users directly in Keycloak (which get also created in the `quarkus-db`). 
  This will create five users: alice, ethan (professors), bob, daisy (students), and charlie (admin), 
  that will get created by the script. Each user has password equal to their username (see:
  [users.csv](https://codeberg.org/lorenzosm/project-manager/src/branch/main/infra/docker/keycloak/init/users.csv)).
- Run the 
  [app seeder](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend/src/test/java/org/codeberg/lorenzosm/testsupport/testdata/seeders/AppSeeder.java)
  in the tests directory to generate some data (the seed is specified in 
  [instancio.properties](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend/src/test/resources/instancio.properties)). 
  For now, you will have to run it **twice**, as the first time it will error with violated unique
  constraint (there is an issue with id generation).

### Accessing the API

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

> 💡 Make sure to authenticate with the admin user (charlie) to be able to view all the generated data.

## Observability

The Compose file contains a service to start a [kafka-ui](https://github.com/provectus/kafka-ui)
container that you may access at [localhost:8084](http://localhost:802) in a browser. The Web UI
allows you to view summary information of the running Kafka cluster (inclusive of topics).

For the time being, you may view logs of each service by using Docker Compose. For instance, to view
logs of the Kafka connector:

```shell
docker compose logs -f kafka-connect
```

> 💡 A comprehensive observability infrastructure is planned in order to more easily track logs,
> traces, and metrics.

## TODO

Missing features, in order of priority:

- [ ] Setting update preferences.
- [ ] Marking updates as read.
- [ ] Efficient keyword based search.
- [ ] Topics and messages.
- [ ] Milestones.
- [ ] FAQs.
- [ ] Projects.
- [ ] Model seen status of announcements for each user
- [ ] Allow clients to select which fields to include in representation
- [ ] Observability infrastructure for logs, traces, and metrics of the system.

Uncertain features (i.e., extent/goal/implementation are unclear):

- [ ] Email domain restriction (e.g., "academic" emails only).
- [ ] Messages tied to resources. Issues: if resource is deleted, discussion is lost; deletion of
  resource followed by new revision upload (e.g., statement-v2.txt) -> loses discussion thread.
  Alternatives: citing resources in topics/messages; or introduce versioning with a stable
  discussion
  across versions; or ...
- [ ] Email integration (to what end? to what extent?).
- [ ] Integration of tasks with external repositories (e.g., Codeberg, GitHub, ...): just a link?
  or more...
- [ ] Meetings and integration with third-party calendars.
- [ ] Exams and integration with third-party software.
- [ ] Migration of AuthZ to [SpiceDB](https://authzed.com/spicedb) (a Google Zanzibar-inspired
  database) for more maintainable
  and testable authorization.
- [ ] Migration to event schema registries.

## Notice

This product uses the National Vulnerability Database API ([NVD](https://nvd.nist.gov/)) but is not
endorsed or certified by the NVD.  
