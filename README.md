<!--
SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager

This is a proof-of-concept application for managing academic assignments:

- professors can set up spaces where tasks are created, assigned to teams of candidates (role that
  students may join the space with), tracked to completion, and added to projects.

- spaces feature FAQs, assignment showcases, and announcements to foster a learning environment.

- teams of candidates may have discussions or upload resources for their assigned task, which the
  professor may interact with and view.

- other students may join the space as advisors, thereby being able to assist candidates in their
  assignments, and setting milestones to signal turning points of the assignment to the professor.

- labels may be used to filter through resources, tasks, topics and FAQs.

- requests may be made by students to join each other's teams, to request their team to be
  assigned to a task, to request a review of their assignment, among others.

- updates are persistent notifications used to keep users updated about requests and other
  noteworthy  
  events that occur in the application.

Not all features are completed. See
the [backend](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/app/monolith)
and [frontend](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/app/frontend)
directories for details.

## Running

First follow the
[running](https://github.com/lorenzo-serchi/academic-project-manager/blob/main/app/monolith/README.md#local-development-environment)
guide for the development environment. Then, execute:

```shell
ng serve
```

from the
[frontend directory](https://github.com/lorenzo-serchi/academic-project-manager/tree/main/app/frontend).

> 💡 Make sure to authenticate with the admin user 'charlie' (password 'charlie') to be able to
> view all the generated data.
