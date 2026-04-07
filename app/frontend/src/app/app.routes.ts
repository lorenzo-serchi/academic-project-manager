/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Routes } from '@angular/router';
import { roleGuard } from './core/guards/role-guard';
import { PageNotFoundView } from './shared/components/page-not-found/page-not-found-view.component';
import { DashboardView } from './features/dashboard/dashboard-view.component';
import { LayoutView } from './shared/components/layout/layout.view';
import { ExploreSpacesView } from './features/spaces/explore-spaces/explore-spaces.view';
import { ForbiddenView } from './shared/components/forbidden/forbidden-view.component';
import { ProjectView } from './features/project/project-view.component';
import { joinedSpacesResolver } from './features/spaces/joined-spaces/joined-spaces.resolver';
import { JoinedSpacesView } from './features/spaces/joined-spaces/joined-spaces.view';
import { SpaceHomeView } from './features/spaces/space/space-home/space-home.view';
import { SpaceTasksView } from './features/spaces/space/space-tasks/space-tasks.view';
import { SpaceTeamsView } from './features/spaces/space/space-teams/space-teams.view';
import { SpaceFaqsView } from './features/spaces/space/space-faqs/space-faqs.view';
import { spaceResolver } from './features/spaces/space/space.resolver';
import { SpaceView } from './features/spaces/space/space.view';
import { SpaceMembersView } from './features/spaces/space/space-members/space-members.view';
import { SpaceLabelsView } from './features/spaces/space/space-labels/space-labels.view';
import { spaceLabelsResolver } from './features/spaces/space/space-labels/space-labels.resolver';
import { UserRole } from './shared/model/user/user-role';
import { AssignmentComponent } from './features/assignment/assignment.component';
import { assignmentResolver } from './features/assignment/assignment.resolver';
import { SpaceAssignmentsComponent } from './features/spaces/space/space-assignments/space-assignments.component';
import { AssignmentHomeComponent } from './features/assignment/assignment-home/assignment-home.component';
import { AssignmentResourcesComponent } from './features/assignment/assignment-resources/assignment-resources.component';
import { AssignmentTopicsComponent } from './features/assignment/assignment-topics/assignment-topics.component';
import { resourcesResolver } from './features/assignment/assignment-resources/resources.resolver';

// TODO [accessibility] add page titles
export const routes: Routes = [
  {
    path: '',
    component: LayoutView,
    children: [
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'spaces/explore',
      },
      {
        path: 'assignments/:id',
        component: AssignmentComponent,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
        },
        resolve: {
          assignment: assignmentResolver,
        },
        children: [
          {
            path: '',
            pathMatch: 'full',
            redirectTo: 'home',
          },
          {
            path: 'home',
            component: AssignmentHomeComponent,
          },
          {
            path: 'resources',
            children: [
              {
                path: '**',
                component: AssignmentResourcesComponent,
                resolve: {
                  resources: resourcesResolver,
                },
              },
            ],
          },
          {
            path: 'topics',
            component: AssignmentTopicsComponent,
          },
        ],
      },
      {
        path: 'dashboard',
        component: DashboardView,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
        },
      },
      {
        path: 'spaces',
        component: JoinedSpacesView,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
        },
        resolve: {
          spacesInitialPage: joinedSpacesResolver,
        },
      },
      {
        path: 'spaces/explore',
        component: ExploreSpacesView,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin, UserRole.Anonymous],
        },
      },
      {
        path: 'spaces/:id',
        component: SpaceView,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
        },
        resolve: {
          space: spaceResolver,
        },
        children: [
          {
            path: '',
            pathMatch: 'full',
            redirectTo: 'home',
          },
          {
            path: 'home',
            component: SpaceHomeView,
          },
          {
            path: 'tasks',
            component: SpaceTasksView,
          },
          {
            path: 'assignments',
            component: SpaceAssignmentsComponent,
          },
          {
            path: 'members',
            component: SpaceMembersView,
          },
          {
            path: 'teams',
            component: SpaceTeamsView,
          },
          {
            path: 'faqs',
            component: SpaceFaqsView,
          },
          {
            path: 'labels',
            component: SpaceLabelsView,
            // FIXME: [ux] this causes a whole DOM flash
            resolve: {
              labels: spaceLabelsResolver,
            },
          },
        ],
      },
      { path: 'projects', component: ProjectView },
    ],
  },
  { path: 'forbidden', component: ForbiddenView },
  { path: '**', component: PageNotFoundView },
];
