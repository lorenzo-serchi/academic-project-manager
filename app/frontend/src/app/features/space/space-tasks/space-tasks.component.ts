/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, signal } from '@angular/core';
import { Splitter } from 'primeng/splitter';
import { TaskListComponent } from './task-list/task-list.component';
import { TaskDetailComponent } from './task-detail/task-detail.component';
import { Task } from '../../../types/domain/task/task';
import { FormBuilder, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ButtonDirective } from 'primeng/button';
import { AuthService } from '../../../core/services/auth/auth.service';
import { MessageService } from 'primeng/api';
import { ActivatedRoute, Router } from '@angular/router';
import { MaterialSymbol } from '../../../types/material-symbol';
import { LayoutService } from '../../../core/services/layout/layout.service';
import { NgTemplateOutlet } from '@angular/common';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { TaskService } from '../../../api/services/task/task.service';
import { TaskFetchOptionalField } from '../../../api/services/task/query/task-fetch-optional-field';

@Component({
  selector: 'app-space-tasks',
  imports: [
    Splitter,
    TaskListComponent,
    TaskDetailComponent,
    FormsModule,
    ReactiveFormsModule,
    ButtonDirective,
    NgTemplateOutlet,
  ],
  templateUrl: './space-tasks.component.html',
  styleUrl: './space-tasks.component.css',
})
// FIXME [maintainability] cleanup component
export class SpaceTasksComponent {
  // space signals
  readonly space = inject(ActiveSpaceStore).space;

  // FIXME [maintainability] cleanup
  readonly spaceId = computed(() => this.space()?.id);
  readonly spaceOrganizer = computed(() => this.space()?.organizer);
  // task listing
  selectedTask?: Task;
  selectedTaskSummary?: Task;
  // tasks (for not separated view)
  readonly tasks = signal<Task[]>([]);
  // requested tasks
  readonly requestedTasks = signal<Task[]>([]);
  // not requested tasks
  readonly notRequestedTasks = signal<Task[]>([]);
  readonly draftedFilter = signal(false);
  // TODO [feature] save in local storage
  protected listViewActive = false;
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly screen = inject(LayoutService);
  private readonly taskService = inject(TaskService);
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  readonly userIsOrganizer = computed(() => {
    const userId = this.authService.user()?.id;
    return userId !== undefined && userId === this.spaceOrganizer()?.id;
  });
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly messageService = inject(MessageService);

  constructor() {
    // const commonQueryParams: Signal<TaskListQuery> = computed(() => {
    //   return {
    //     assigned: false,
    //     textSearchQuery: this.searchQueryFilter(),
    //     labelIdIn: Array.from(this.labelFilter().keys()),
    //     spaceIdIn: [this.spaceId() ?? ''],
    //     limit: 10,
    //   };
    // });
    // this.tasksQuery = computed(() => {
    //   return {
    //     ...commonQueryParams(),
    //     drafted: this.draftedFilter(),
    //     nextCursor: this.tasksCursor(),
    //   };
    // });
    // this.requestedTasksQuery = computed(() => {
    //   return {
    //     ...commonQueryParams(),
    //     creatorUserId: this.spaceOrganizer()?.id,
    //     hasPendingRequest: true,
    //     nextCursor: this.requestedTasksCursor(),
    //     sortRules: [
    //       {
    //         sortField: TaskSortField.PendingRequests,
    //         sortDirection: SortDirection.Desc,
    //       },
    //     ],
    //   };
    // });
    // this.notRequestedTasksQuery = computed(() => {
    //   return {
    //     ...commonQueryParams(),
    //     creatorUserId: this.draftedFilter() ? this.authService.user()?.id : undefined,
    //     hasPendingRequest: false,
    //     drafted: this.draftedFilter(),
    //     nextCursor: this.notRequestedTasksCursor(),
    //     sortRules: [
    //       {
    //         sortField: TaskSortField.ModifiedAt,
    //         sortDirection: SortDirection.Desc,
    //       },
    //     ],
    //   };
    // });
    // effect(() => {
    //   this.reloadTasks();
    // });
  }

  onSelectionChange(task?: Task) {
    if (task === undefined) {
      this.selectedTask = undefined;
    } else {
      this.taskService
        .getTask({
          id: task.id,
          fetchOptions: {
            fieldsToInclude: [TaskFetchOptionalField.Creator, TaskFetchOptionalField.Capabilities],
          },
        })
        .subscribe((task: Task) => (this.selectedTask = task));
    }
  }

  // applySearchQuery(query: string) {
  //   this.searchQueryFilter.set(query);
  //   this.reloadTasks();
  // }
  //
  // applyDraftedFilter() {
  //   this.reloadTasks();
  // }
  //
  // reloadTasks() {
  //   if (this.userIsOrganizer()) {
  //     this.loadRequestedTasks();
  //     this.loadNotRequestedTasks();
  //   } else {
  //     this.loadTasks();
  //   }
  // }
}
