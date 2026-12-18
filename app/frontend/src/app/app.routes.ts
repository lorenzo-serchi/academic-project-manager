/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Routes } from '@angular/router';
import { ExploreSpacesView } from './features/spaces/explore-spaces/explore-spaces.view';
import { JoinedSpacesComponent } from './features/spaces/joined-spaces/joined-spaces.component';
import { SpacesComponent } from './features/spaces/spaces.component';
import { UserRole } from './types/domain/user/user-role';
import { roleGuard } from './core/guards/role-guard';
import { LayoutView } from './core/layout/layout.view';
import { SpaceComponent } from './features/space/space.component';
import { SpaceHomeComponent } from './features/space/space-home/space-home.component';
import { SpaceTasksComponent } from './features/space/space-tasks/space-tasks.component';
import { TaskComponent } from './shared/components/domain/task/task.component';
import { SpaceAssignmentsComponent } from './features/space/space-assignments/space-assignments.component';
import { SpaceMembersView } from './features/space/space-members/space-members.view';
import { SpaceTeamsComponent } from './features/space/space-teams/space-teams.component';
import { TeamComponent } from './shared/components/domain/team/team.component';
import { SpaceFaqsView } from './features/space/space-faqs/space-faqs.view';
import { SpaceLabelsComponent } from './features/space/space-labels/space-labels.component';
import { ForbiddenView } from './shared/components/util/forbidden/forbidden-view.component';
import { PageNotFoundView } from './shared/components/util/page-not-found/page-not-found-view.component';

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
      // TODO [api] this code is commented since these features are being aligned with the updated api
      //     {
      //       path: 'assignments/:id',
      //       component: AssignmentComponent,
      //       canActivate: [roleGuard],
      //       data: {
      //         roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
      //       },
      //       // FIXME [ux] remove (page flash)
      //       resolve: {
      //         assignment: assignmentResolver,
      //       },
      //       children: [
      //         {
      //           path: '',
      //           pathMatch: 'full',
      //           redirectTo: 'home',
      //         },
      //         {
      //           path: 'home',
      //           component: AssignmentHomeComponent,
      //         },
      //         {
      //           path: 'resources',
      //           children: [
      //             {
      //               path: '**',
      //               component: AssignmentResourcesComponent,
      //             },
      //           ],
      //         },
      //         {
      //           path: 'topics',
      //           component: AssignmentTopicsComponent,
      //         },
      //         {
      //           path: 'topics/:id',
      //           component: TopicComponent,
      //           // FIXME [ux] remove (page flash)
      //           resolve: {
      //             topic: topicResolver,
      //           },
      //         },
      //       ],
      //     },
      //     {
      //       path: 'dashboard',
      //       component: DashboardView,
      //       canActivate: [roleGuard],
      //       data: {
      //         roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
      //       },
      //     },
      //
      //     {
      //       path: 'settings',
      //       component: SettingsView,
      //       children: [
      //         {
      //           path: '',
      //           pathMatch: 'full',
      //           redirectTo: 'appearance',
      //         },
      //         {
      //           path: 'appearance',
      //           component: AppearanceSettingsComponent,
      //         },
      //         {
      //           path: 'notifications',
      //           component: NotificationsSettingsComponent,
      //           canActivate: [roleGuard],
      //           data: {
      //             roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
      //           },
      //         },
      //       ],
      //     },
      {
        path: 'spaces',
        component: SpacesComponent,
        children: [
          {
            path: '',
            pathMatch: 'full',
            redirectTo: 'home',
          },
          {
            path: 'home',
            component: JoinedSpacesComponent,
            canActivate: [roleGuard],
            data: {
              roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
            },
            title: 'Joined Spaces',
          },
          {
            path: 'explore',
            component: ExploreSpacesView,
            title: 'Explore Spaces',
          },
        ],
      },
      {
        path: 'spaces/:id',
        component: SpaceComponent,
        canActivate: [roleGuard],
        data: {
          roles: [UserRole.Student, UserRole.Professor, UserRole.Admin],
        },
        children: [
          {
            path: '',
            pathMatch: 'full',
            redirectTo: 'home',
          },
          {
            path: 'home',
            component: SpaceHomeComponent,
            title: 'Space Home',
          },
          {
            path: 'tasks',
            component: SpaceTasksComponent,
            title: 'Space Tasks',
          },
          {
            path: 'tasks/:id',
            component: TaskComponent,
            title: 'Task Details',
          },
          {
            path: 'assignments',
            component: SpaceAssignmentsComponent,
            title: 'Space Assignments',
          },
          {
            path: 'members',
            component: SpaceMembersView,
            title: 'Space Members',
          },
          {
            path: 'teams',
            component: SpaceTeamsComponent,
            title: 'Space Teams',
          },
          {
            path: 'teams/:id',
            component: TeamComponent,
            title: 'Team Details',
          },
          {
            path: 'faqs',
            component: SpaceFaqsView,
            title: 'Space FAQs',
          },
          {
            path: 'labels',
            children: [
              {
                path: '**',
                component: SpaceLabelsComponent,
              },
            ],
            title: 'Space Labels',
          },
        ],
      },
      //     { path: 'projects', component: ProjectView },
    ],
  },
  { path: 'forbidden', component: ForbiddenView },
  { path: '**', component: PageNotFoundView },
];
