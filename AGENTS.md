<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# AGENTS.md — Project Manager

See [README.md](README.md) for what the app does and how to run it.

## Standards

Prefer established standards over custom conventions — this rule applies to the whole project:

- Agent instructions live in `AGENTS.md` files per the [agents.md](https://agents.md) standard.
  This root file is authoritative: every tool reads it. Nested `AGENTS.md` files (the ones below)
  extend it per subtree — supported by the standard for monorepos, with the file closest to the
  edited file winning on conflict — but not every tool reads them, so anything critical must be
  stated in this root file.
- Skills, if ever added, go in `.agents/skills/<name>/SKILL.md` per the
  [Agent Skills](https://agentskills.io) standard. `.agents/` is for skills, not for instructions.
- Vendor-specific instruction files (e.g. `.github/copilot-instructions.md`), if ever needed,
  must reference or symlink `AGENTS.md`, never duplicate it.
- No custom index/documentation formats: if a standard exists for something, use it.

## Commits

Conventional Commits v1.0.0 ([spec](https://www.conventionalcommits.org/en/v1.0.0/)):

- Keep each commit to one logical change that builds on its own.
- Format: `type(scope): subject`, with the scope in kebab-case. Choose it deliberately: name the
  most specific module or area that covers the whole commit (e.g. `space`, `persistence`,
  `agents`). Check `git log` first and reuse an existing scope if one fits. Leave it out only when
  no single area covers the commit.
- Types: `feat` and `fix` (normative) plus `revert`, `build`, `ci`, `chore`, `docs`, `perf`,
  `refactor`, `style`, `test` (allowed extensions). No custom types — infra/deployment changes
  use `build` or `chore`.
- Subject: imperative mood, lowercase first letter, no trailing period.
- Breaking changes: `!` after type/scope and/or a `BREAKING CHANGE:` footer.
- Enforced by commitlint (`@commitlint/config-conventional`) once CI exists.
- AI attribution: agents are never authors. Do not add `Co-Authored-By:` or session/tool-link
  trailers. When an agent produced or assisted a commit, end the message with one trailer in the
  form `Assisted-by: <agent> (<model>)` (e.g. `Assisted-by: Claude Code (Sonnet 5.5)`), with no
  email address.

## Style

- Java formatting: google-java-format, configured locally in the IDE only (the `.idea/` directory is
  not committed), so it is not enforced by the build. maven-checkstyle-plugin (google_checks) is
  bound to the Maven `test` phase, but its configuration is known to be broken: if it fails, report
  the violations and **never fix them autonomously** (only when Lorenzo is reviewing).
- Frontend: prettier (`.prettierrc`) + eslint (`npm run lint`); TypeScript strict.
- `infra/` has no lint tooling.
- There is no CI (no `.github/`) yet: nothing runs automatically. Run `reuse lint` and check the
  commit format by hand before committing.
- To-dos: agents add new items to [TODO.md](TODO.md), an inbox that is emptied at a weekly triage.
  `TODO`/`FIXME` comments in the code are unranked context and are deleted in the commit that fixes
  them.

## Layout

| Path                  | Contents                                                                          | Agent instructions                  |
| --------------------- | --------------------------------------------------------------------------------- | ----------------------------------- |
| `app/monolith/`       | Backend source and build                                                          | [AGENTS.md](app/monolith/AGENTS.md)  |
| `app/frontend/`       | Frontend source and build                                                         | [AGENTS.md](app/frontend/AGENTS.md) |
| `app/shared/openapi/` | OpenAPI contract (`openapi.yaml` / `openapi.json`) — generated from the running backend (`npm run fetch-openapi-spec` in `app/frontend`, backend on :8081) and committed, never hand-edited. The committed file is what the frontend client is generated from, so regenerate and commit it in the same commit as any backend API change (how to automate this is undecided, see [TODO.md](TODO.md)). `openapi.json` feeds the frontend's generated API client, `openapi.yaml` is the grep-able API index (search it for endpoints instead of scanning `*Resource.java`) | —                          |
| `infra/`              | Dev and staging infrastructure                                                    | [AGENTS.md](infra/AGENTS.md)        |
| `.agents/skills/`     | Agent skills (agentskills.io standard) — workflow instructions loaded on demand    | —                                  |

## Prerequisites

- JDK 21+
- Node 22 and npm 11 or newer (Node 22 ships npm 10: upgrade npm separately)
- Docker with Compose
- Python 3 (only for the Keycloak seed script in `infra/`)

## Testing

- Backend unit tests (`*Test.java`, surefire) run with `./mvnw test` and need no Docker. This
  includes the ArchUnit architecture rules in `src/test/java/.../architecture/`.
- Backend integration tests (`*IT.java`, failsafe) run with `./mvnw verify` and need a running
  Docker daemon (Testcontainers). Cloud agent sessions have Docker installed but not running: start
  it with `dockerd > /tmp/dockerd.log 2>&1 &` and wait about 5 seconds first. Maven stops at the
  first failing phase, so integration tests only run once the unit tests pass.
- Integration tests count SQL queries with P6Spy to catch N+1 problems. The counts are the lowest
  found so far, not a proven minimum.
- Frontend tests are not set up yet (Karma needs a browser and has not been reviewed): do not rely
  on `npm test`; run `npm run lint` and `npm run build` instead.
- Known state: 7 backend unit tests currently fail. The goal is a fully
  green suite so regressions are caught.

Rules for all tests:

- Never skip, disable, delete or weaken a failing test to get green.
- Never change an existing test, an expected value or a P6Spy query count unless the code change
  requires it, and then only with Lorenzo's approval (state it in the commit and in your report).

## Reproducible builds

The same commit must produce the same artifacts. Do not undo any of this without asking:

- **Pinned versions.** Everything is pinned exactly: Maven dependencies and plugins via `pom.xml`
  properties, npm via the committed `package-lock.json` (`npm ci`), docker images and Python packages
  by exact tag or version. Never use `latest`, ranges or unversioned entries.
- **One npm major.** npm 10 and 11 write different lockfiles, so npm >= 11 is required.
- **No automatic updates.** Version updates are manual, separate commits (commands in
  [app/monolith/AGENTS.md](app/monolith/AGENTS.md)). No build step may change versions.
- **Fixed archive timestamp.** `project.build.outputTimestamp` in `app/monolith/pom.xml` is constant on
  purpose.
- **`THIRD_PARTY`.** Every monolith build regenerates `app/monolith/src/main/resources/META-INF/THIRD_PARTY`;
  commit it with any dependency addition, removal or update.

## Rules for all areas

- **Licensing**: every new file must carry the SPDX header — [REUSE.toml](REUSE.toml) defines the
  exact text and applies it to all files. `reuse lint` must stay green (run it by hand; no CI yet).
  Follow the [REUSE spec](https://reuse.software/spec/) itself, not only the linter: license texts
  live only in `LICENSES/<SPDX-id>.txt` at the root, never as `LICENSE.md` or similar next to
  files. Credit third-party files (e.g. vendored skills) with a `REUSE.toml` annotation
  (`precedence = "override"`, upstream holder and license) and name the source and commit in the
  commit message.
- **Copyright year**: when you modify a file that has an SPDX header, make sure its
  `SPDX-FileCopyrightText` year includes the current year (extend `2025` to `2025-2026`; leave a
  range that already includes it). Never change the holder, and leave headers naming other holders
  (Quarkus, Keycloak, Apache, ...) and generated files alone.
- **Generated code**: never edit generated files by hand, regenerate instead. What is generated
  and how is documented in the area files (currently only the frontend API client — see
  [app/frontend/AGENTS.md](app/frontend/AGENTS.md)).
- When you change something an `AGENTS.md` describes, update that file in the same commit.

## Planning

- When grilling, ask one question at a time.
