<!--
SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
SPDX-License-Identifier: MIT
-->

# Project Manager

This is a proof-of-concept back-end application for managing academic assignments:

- professors can set up spaces where tasks are created, assigned to teams of candidates (role that
  students may join the space with), tracked to completion, and added to projects.

- spaces feature FAQs, assignment showcases, and announcements to foster a learning environment.

- teams of candidates may have discussions or upload resources for their assigned task, which the
  professor may interact with and view.

- other students may join the space as advisors, thereby being able to assist candidates in their
  assignments, and setting milestones to signal turning points of the assignment to the professor.

- labels may be used to filter through resources, tasks, topics and FAQs.

- requests may be made by students to join each other's teams, to request their team to be assigned
  to a task, to request a review of their assignment, among others.

- updates are persistent notifications used to keep users updated about requests and other
  noteworthy  
  events that occur in the application.

Not all features are completed. See
the [backend](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend)
and [frontend](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/frontend)
directories for details.

### Running (TODO)

As of this writing, in order to manually deploy and try out the app there are multiple steps to
follow, each with their own quirks. It's not too complicated, but may be a hassle if the intent is
to just try it out.

> 💡 if you wish to attempt anyway (I give no guarantee of success as of now), you can first follow the README in the
> [backend](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/backend) directory,
> and then run
> ```shell
> ng serve
>```
> from the [frontend](https://codeberg.org/lorenzosm/project-manager/src/branch/main/app/frontend)
> one (make sure you add `keycloak` as a local DNS entry in your `etc/hosts` **before** doing 
> anything instructed in the aformentioned docs).

In the following days I will put together a simpler setup (e.g., such that you may run it all with 
a simple `docker compose up`).