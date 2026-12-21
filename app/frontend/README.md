<!--
SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager (frontend)

This directory contains the frontend code for the project manager application. It makes use of the
[monolith](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/app/monolith)'s API.

## Brief overview

The app is built using the [Angular](https://angular.dev/) framework and the
[PrimeNG](https://primeng.org/) UI component library. [Tailwind](https://tailwindcss.com/) is used
for styling.

Integration with the backend's API is supported by a client generated from its OpenAPI schema
by the ([ng-openapi-gen](https://www.npmjs.com/package/ng-openapi-gen)) project.

Integration with Keycloak is supported by the
[Keycloak Angular](https://www.npmjs.com/package/keycloak-angular) project.

> ⚠️ PrimeNG recently (v22) received a [license change](https://primeng.dev/migration/v22)
> incompatible with this project's philosophy, as such a strangler pattern is underway to migrate
> away from it

## Running (local dev environment)

Make sure you followed the instructions to run the backend (in a local dev environment). Then, to
start a local development server, run:

```bash
ng serve
```

once the server is running, open your browser and navigate
to [localhost:4200](http://localhost:4200/).

## TODO

There are various features that has been removed and are being re-introduced to account for changed
dependencies (api and structure of the frontend codebase).
