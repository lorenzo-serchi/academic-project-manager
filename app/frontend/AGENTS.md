<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# AGENTS.md — frontend

Angular application (v21, standalone components — `bootstrapApplication` in `src/main.ts`) for
the backend in [../monolith/AGENTS.md](../monolith/AGENTS.md); auth via Keycloak
(`keycloak-angular`), UI with PrimeNG + Tailwind (see [README.md](README.md)). Code lives in
`src/app/`.

Repo-wide rules (SPDX headers, generated code, keeping AGENTS.md files updated):
[../../AGENTS.md](../../AGENTS.md).

## Commands

```shell
npm ci                # install dependencies (package-lock.json is committed — use npm ci, not npm install)
                      # needs Node 22 and npm >= 11, enforced via engines/.npmrc, see .nvmrc
npm start             # ng serve — dev server on localhost:4200 (see README.md)
npm run build         # production build
npm test              # ng test (Karma + Chrome) — NOT set up/reviewed yet, don't rely on it; use lint + build
npm run lint          # eslint
npm run openapi-gen   # fetches the spec from a backend running on :8081 into ../shared/openapi, then regenerates the API client
```

## Structure

| Path | Contents |
| --- | --- |
| `src/main.ts`, `src/app/app.config.ts`, `src/app/app.routes.ts` | Bootstrap, providers, all routes (entry point for navigation) |
| `src/app/features/spaces/` | Space lists: `explore-spaces`, `joined-spaces` (`/` redirects to `spaces/explore`) |
| `src/app/features/space/` | Single-space views: `space-home`, `space-tasks`, `space-assignments`, `space-teams`, `space-members`, `space-faqs`, `space-labels`, dialogs |
| `src/app/core/` | `guards/` (role guard), `interceptors/` (error), `layout/`, `services/` (auth, navigation, theme), `stores/` (space store) |
| `src/app/api/` | API layer (see conventions) |
| `src/app/types/` | `domain/` — hand-written domain types mirroring the backend; `tree/` |
| `src/app/shared/` | Reusable `components/` (domain + util) and `pipes/` |
| `src/app/util/` | Shared utilities |

## Conventions

- `src/app/api/generated/` is **generated** by ng-openapi-gen per `ng-openapi-gen.json` from the
  shared OpenAPI contract (location: root [AGENTS.md](../../AGENTS.md)). Never edit it by hand —
  run `npm run openapi-gen`.
- Hand-written API code: `api/services/` wrap the generated services; `api/mappers/` map
  generated `*Dto` models to the domain types in `types/domain/`.
- Cross-feature UI goes in `shared/components/`, not duplicated per feature.
- Style: follow `eslint.config.js` and `.prettierrc`.
