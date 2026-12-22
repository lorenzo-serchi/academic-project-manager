<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# AGENTS.md — infrastructure

Dev and staging infrastructure. Repo-wide rules (SPDX headers, generated code, keeping AGENTS.md
files updated): [../AGENTS.md](../AGENTS.md).

## Commands

```shell
cd infra/dev && docker compose up -d --build   # start all dev services
docker compose logs -f kafka-connect            # follow the connector logs
pip install -r dev/keycloak/init/requirements.txt   # once (Python 3)
python3 dev/keycloak/init/seed-users.py            # manual step, not automatic. Seeds users: alice, ethan, bob, daisy, charlie (password = username, see users.csv)
```

Full walkthrough: [../app/monolith/README.md](../app/monolith/README.md#local-development-environment).

## Services and ports

| Service  | URL                              | Notes                                        |
| -------- | -------------------------------- | -------------------------------------------- |
| Keycloak | [localhost:8080](http://localhost:8080) | realm `dev`, client `postman`          |
| backend  | [localhost:8081](http://localhost:8081) | Quarkus dev UI at `/q/dev-ui`          |
| kafka-ui | [localhost:8084](http://localhost:8084) | Kafka topics overview                   |

## Structure

| Path | Contents |
| --- | --- |
| `dev/docker-compose.yml` | All dev services |
| `dev/keycloak/` | Custom Keycloak image (`Dockerfile`), realm config (`realms/`), user event listener SPI (`spi/`), `init/` (seed script + `users.csv`) |
| `dev/kafka-connectors/quarkus-db/` | Debezium connector publishing transactional-outbox events from the app DB to Kafka |
| `dev/quarkus-db/postgresql.conf` | PostgreSQL tuning for the app database |
| `staging/` | ArgoCD: `root-app.yaml`, `applications/`, `workloads/` |
| `argocd/argocd-cm.yaml` | ArgoCD instance configuration |

## Conventions

- `dev/.env` is committed on purpose: dev-only secrets, never use them anywhere else.
- The Keycloak SPI jar in `dev/keycloak/spi/` is a committed binary (source is on Codeberg).
- Dev login for the app: `charlie` / `charlie` (admin) — all seed users use their username as password.
- The Debezium connector in `dev/kafka-connectors/quarkus-db/` reads the backend's outbox table —
  the backend side of the outbox is documented in [../app/monolith/AGENTS.md](../app/monolith/AGENTS.md);
  change both together.
- Keycloak user changes are mirrored into the app DB by the event listener in `dev/keycloak/spi/`
  (those events are non-atomic).
