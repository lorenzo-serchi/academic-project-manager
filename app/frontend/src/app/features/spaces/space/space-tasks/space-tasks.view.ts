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
import { TaskSortField } from '../../../../shared/model/task/task-sort-rule';
import { SortDirection } from '../../../../shared/model/sort-direction';
import { LabelSummary } from '../../../../shared/model/label/label-summary';
import { LabelComponent } from '../../../../shared/components/label/label.component';

@Component({
  selector: 'app-space-tasks',
  imports: [Splitter, TaskListComponent, TaskSearchComponent, TaskDetailComponent, LabelComponent],
  templateUrl: './space-tasks.view.html',
  styleUrl: './space-tasks.view.css',
})
export class SpaceTasksView implements OnInit {
  spaceId = signal('');
  tasks = signal<TaskSummary[]>([]);
  selectedTask: Task | undefined;
  readonly labelFilters = new Map<string, LabelSummary>();
  private readonly tasksLimit = 10;
  private readonly tasksService = inject(TasksService);
  private readonly route = inject(ActivatedRoute);
  private readonly query: ListTasksQuery = {
    sort: [
      {
        sortField: TaskSortField.ModifiedAt,
        sortDirection: SortDirection.Desc,
      },
    ],
  };

  ngOnInit() {
    this.spaceId.set(this.route.snapshot.parent?.paramMap.get('id') ?? '');
    // TODO improve UX on error
    if (!this.spaceId) throw new Error('Space id not found');
    this.loadTasks();
  }

  onSelectionChange(taskSummary: TaskSummary | undefined) {
    if (taskSummary === undefined) {
      this.selectedTask = undefined;
    } else {
      this.tasksService
        .getTask(taskSummary.id)
        .subscribe((task: Task) => (this.selectedTask = task));
    }
  }

  applyQuery(query: string) {
    this.query.cursor = undefined;
    this.query.text_search_query = query;
    this.tasks.set([]);
    this._loadTasks(this.query);
  }

  labelFilterAdded(label: LabelSummary) {
    if (!this.labelFilters.has(label.id)) {
      this.labelFilters.set(label.id, label);
      if (this.query.label_id_in === undefined) {
        this.query.label_id_in = [label.id];
      } else {
        this.query.label_id_in.push(label.id);
      }
      this.tasks.set([]);
      this._loadTasks(this.query);
    }
  }

  labelFilterRemoved(label: LabelSummary) {
    if (this.labelFilters.has(label.id)) {
      this.labelFilters.delete(label.id);
      this.query.label_id_in = this.query.label_id_in?.filter(l => l !== label.id);
      this.tasks.set([]);
      this._loadTasks(this.query);
    }
  }

  loadTasks() {
    this._loadTasks(this.query);
  }

  loadMoreTasks() {
    if (this.query.cursor) {
      this._loadTasks(this.query);
    }
  }

  private _loadTasks(query: ListTasksQuery) {
    query.space_id_in = [this.spaceId()];
    query.limit = this.tasksLimit;
    this.tasksService.listTasks(query).subscribe({
      next: (page: Page<TaskSummary>) => {
        this.tasks.update(tasks => {
          tasks.push(...(page.data ?? []));
          return tasks;
        });
        this.query.cursor = page.nextCursor;
      },
    });
  }
}
