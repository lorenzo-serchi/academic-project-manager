<!--
SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager (frontend)

This directory contains the frontend code for the project manager application. It makes use of the
[backend](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend)'s API.

## Brief overview

The app is built using the [Angular](https://angular.dev/) framework and the
[PrimeNG](https://primeng.org/) UI component library. [Tailwind](https://tailwindcss.com/) is used
for styling.

Integration with the backend's API is supported by a generated
stub ([ng-openapi-gen](https://www.npmjs.com/package/ng-openapi-gen)) from its OpenAPI schema.

Integration with Keycloak is supported by
the [Keycloak Angular](https://www.npmjs.com/package/keycloak-angular) project.

## Running

Make sure you followed the instructions to run the backend. Then, to start a local development
server, run:

```bash
ng serve
```

once the server is running, open your browser and navigate
to [localhost:4200](http://localhost:4200/).

### TODO

Some of the features planned next:

- [ ] Keyword based search for spaces, tasks, space members, teams, labels, etc... (e.g., using
  BM25 - yet to implement in backend).
- [ ] Ability to search for professors in 'Explore spaces' view, and infinite scroll
- [ ] 'Space team-details' view
- [ ] 'Space task-details' view
- [ ] 'Task editor' view
- [ ] Initial assignment view (homepage, resources, and discussions)
- [ ] 'Space FAQ-detail' view
- [ ] Notifications (Updates): clickable dropdown next to avatar in top-bar
- [ ] Requests view
- [ ] User profile
- [ ] 'Dashboard' view

and other improvements:

- [ ] Responsiveness
- [ ] i18n
- [ ] Use a custom scrollbar instead of native browser one

### Issues

Issues currently being ironed out include:

- [ ] DOM flash and layout shift when (re)loading data after component initialization or when
  using
  resolvers (e.g., in 'Explore spaces' view when sorting by name, in 'Space team-list' view on first
  load, etc...)
- [ ] Labels hierarchy not loading with sufficient depth for PrimeNG tree to display the option to
  load more
- [ ] How to best handle labels in the 'Space tasks-list' component (e.g., when there are a lot of
  them)

backlog:

- [ ] Use anchors instead of buttons for navigation
- [ ] 