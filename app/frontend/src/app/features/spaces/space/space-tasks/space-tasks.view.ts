/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit, signal } from '@angular/core';
import { Splitter } from 'primeng/splitter';
import { TaskListComponent } from './task-list/task-list.component';
import { TaskSearchComponent } from './task-search/task-search.component';
import { TaskDetailComponent } from './task-detail/task-detail.component';
import { ActivatedRoute } from '@angular/router';
import { TasksService } from '../../../../core/services/tasks/tasks.service';
import { TaskSummary } from '../../../../shared/model/task/task-summary';
import { Task } from '../../../../shared/model/task/task';
import { ListTasksQuery } from '../../../../shared/model/task/list-tasks-query';
import { Page } from '../../../../shared/model/page';

@Component({
  selector: 'app-space-tasks',
  imports: [Splitter, TaskListComponent, TaskSearchComponent, TaskDetailComponent],
  templateUrl: './space-tasks.view.html',
  styleUrl: './space-tasks.view.css',
})
export class SpaceTasksView implements OnInit {
  spaceId = '';
  tasks: TaskSummary[] = [];
  selectedTask: Task | undefined;
  dataLoading = signal<boolean>(true);
  private tasksCursor: string | undefined;
  private readonly tasksService = inject(TasksService);
  private readonly route = inject(ActivatedRoute);
  private readonly tasksLimit = 40;

  ngOnInit() {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) throw new Error('Space id not found');
  }

  onSelectionChange(taskSummary: TaskSummary | undefined) {
    if (taskSummary) {
      this.tasksService.getTask(taskSummary.id).subscribe({
        next: task => {
          this.selectedTask = task;
        },
      });
    } else {
      this.selectedTask = undefined;
    }
  }

  loadTasks(query: ListTasksQuery) {
    this.tasks = [];
    this.tasksCursor = undefined;
    this._loadTasks(query);
  }

  loadMoreTasks(query: ListTasksQuery) {
    if (this.tasksCursor) {
      query.cursor = this.tasksCursor;
      this._loadTasks(query);
    }
  }

  private _loadTasks(query: ListTasksQuery) {
    query.space_id_in = [this.spaceId];
    query.limit = this.tasksLimit;
    this.tasksService.listTasks(query).subscribe({
      next: (page: Page<TaskSummary>) => {
        this.tasks.push(...(page.data ?? []));
        this.tasksCursor = page.nextCursor;
        this.dataLoading.set(false);
      },
    });
  }
}
