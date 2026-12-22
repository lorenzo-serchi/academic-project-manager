<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# AGENTS.md — backend (monolith)

Quarkus application exposing the app's REST API: JPA/Hibernate + PostgreSQL (Flyway migrations),
Kafka + Debezium for the transactional outbox, OIDC authentication via Keycloak. Architecture:
hexagonal / clean / DDD — rationale in [README.md](README.md).

Java base package `io.github.lorenzo_serchi.projectmanager`, rooted at
`src/main/java/io/github/lorenzo_serchi/projectmanager/` (abbreviated `<base>` below).

Repo-wide rules (SPDX headers, generated code, keeping AGENTS.md files updated):
[../../AGENTS.md](../../AGENTS.md).

## Commands

```shell
./mvnw quarkus:dev   # dev mode; requires the dev infra up — services and ports in ../../infra/AGENTS.md
./mvnw test          # unit tests (*Test.java, surefire) + ArchUnit; no Docker; also runs checkstyle (config known broken, see ../../AGENTS.md)
./mvnw verify        # unit + integration tests (*IT.java, failsafe; Testcontainers needs a running Docker daemon, P6Spy query counting)
```

Builds are reproducible (rules in [../../AGENTS.md](../../AGENTS.md)).

Dependency updates are manual, separate commits:

```shell
./mvnw versions:display-property-updates@display-missing-updates      # list available updates
./mvnw versions:update-properties@update-quarkus                      # quarkus: major updates only
./mvnw versions:update-properties@update-other-dependencies           # others: no major updates
```

Every build regenerates `src/main/resources/META-INF/THIRD_PARTY` in place. It only changes when a
dependency is added, removed or updated: run a build after such a change and commit the refreshed file
together with it.

## Structure

Three layers, duplicated in two roots — dependencies point inward only (enforced by ArchUnit
tests in `src/test/java`):

- `core/` — business features (module map below)
- `common/` — cross-cutting: `adapters/` (security, validation, time, scheduling, messaging,
  persistence, rest), `application/`, `domain/model/` (entity, events, capabilities, repository,
  specification, exceptions), `util/`

Per layer: `adapters/` (rest: resources + DTOs + mappers + authorization + capabilities;
persistence: repositories; messaging: consumers), `application/` (orchestrating services —
implementations in `services/internal/` — plus dto, mappers, query), `domain/` (model: entities,
value objects, events, specifications; services: domain services).

Each domain module `x` follows a stable pattern across layers:
`core/domain/model/x/`, `core/domain/services/` (sometimes a subpackage, e.g. `request/`),
`core/application/services/XService.java`, `core/adapters/rest/x/` (`XResource.java`),
`core/adapters/persistence/x/`, `core/adapters/messaging/x/`.

| Module | Responsibility |
| --- | --- |
| `space` | Professor-created space; root aggregate of most others |
| `spacemember` | User membership in a space with a role (candidate, advisor, ...) |
| `task` | Task created inside a space |
| `team`, `teammember` | Team of candidates; its membership |
| `assignment` | Assignment of a task to a team within a space |
| `assignmentprogressreview` | Professor review of an assignment's progress |
| `milestone` | Turning-point milestone set by advisors on an assignment |
| `project` | Project a completed assignment is added to |
| `resource` | File/resource uploaded by a team for its assignment |
| `resourcecomment`, `resourceaction` | Comments on, and typed actions on, resources |
| `topic`, `topicmessage` | Team discussion topic; its messages |
| `faq`, `announcement` | Space FAQ; space announcement |
| `label` | Label used to filter resources, tasks, topics, FAQs |
| `request` | Requests (join team, request task assignment, review, ...); many subtypes |
| `inbox` | Persistent per-user notifications ("updates") |
| `spacestatistics` | Aggregated statistics for a space |
| `user` | Local read model of the Keycloak user, kept in sync via events (mechanism: [../../infra/AGENTS.md](../../infra/AGENTS.md)) |

Key resources/config:

- `src/main/resources/application.yml` — all runtime config
- `src/main/resources/db/migration/V*.sql` — Flyway schema (`V1.0.0__monolith.sql` is the base)
- `src/main/resources/messages_{en,it}.properties`, `META-INF/validation/ValidationMessages_*.properties` — i18n bundles
- `src/test/java/.../util/testdata/AppSeeder.java` — seed data for dev

## Conventions

- Entry point for the API: `core/adapters/rest/space/SpaceResource.java` (one `*Resource.java` per
  module); the OpenAPI contract itself lives at the repo level (see [../../AGENTS.md](../../AGENTS.md)).
- Relationships are lazy by default; repositories take fields-to-load (entity graphs) to avoid
  N+1 (integration tests count queries via P6Spy). Query repositories return immutable DTOs.
- List endpoints: cursor-based pagination + Specification pattern (JPA Criteria API) filters.
- Domain events go through the transactional outbox (Debezium CDC → Kafka); Jackson-serialized, no
  schema versioning.
- Flyway migrations are append-only (`V1.0.x`): add a new migration, never edit an applied one.
- API errors: Problem Details (RFC 9457) + Bean Validation + the i18n bundles above.
- Formatting: google-java-format, configured locally in the IDE only (not committed, not enforced by the build).
