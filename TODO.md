<!--
SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# TODO

Unranked inbox for new to-do items. Agents add new items here; the file is emptied at a weekly
triage.
Inline `TODO`/`FIXME` comments in the code are unranked context, not part of this inbox.

## Backend

- Fix the maven-checkstyle-plugin configuration (google_checks, bound to `test`), then fix the
  violations with Lorenzo reviewing.
- Keep `app/shared/openapi/openapi.json` in sync with the backend automatically. Investigate
  `quarkus.smallrye-openapi.store-schema-directory` (schema written at build time without a running
  server) and a test that fails when the committed spec is stale.
- Event (de)serialization has no schema versioning (Jackson); find a better solution.
- Observability for staging/production (logs, traces, metrics); staging/production on k8s.
- Revisit: SpotBugs/FindSecBugs binding (unused version properties remain), `.editorconfig`, YAML
  lint for `infra/`.
- Commit the google-java-format IDE configuration so formatting is reproducible.

## Frontend

- Features removed and being re-introduced after the API/structure changes.
- Frontend tests (Karma + Chrome) have not been reviewed: set up headless runs.
- Re-enable and align the eslint `boundaries` rules with the current `src/app` structure.
- Migrate away from PrimeNG (license change in v22).
- `format` scripts and pre-commit hooks.

## Repository

- Add CI (`.github/`): commitlint, `reuse lint`, build and tests.
- Keycloak SPI links still point to Codeberg (the SPI lives there).
