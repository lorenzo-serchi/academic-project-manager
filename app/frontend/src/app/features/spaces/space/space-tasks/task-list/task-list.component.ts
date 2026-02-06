/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, OnInit, output } from '@angular/core';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { PrimeNgTableAdapterService } from '../../../../../core/mappers/prime-ng-table-adapter.service';
import { DatePipe } from '@angular/common';
import { LabelComponent } from '../../../../../shared/components/label/label.component';
import { RouterLink } from '@angular/router';
import { Skeleton } from 'primeng/skeleton';
import { TaskSummary } from '../../../../../shared/model/task/task-summary';
import { ListTasksQuery } from '../../../../../shared/model/task/list-tasks-query';
import {
  TaskSortField,
  TaskSortRule,
  toTaskSortField,
} from '../../../../../shared/model/task/task-sort-rule';
import { SortDirection } from '../../../../../shared/model/sort-direction';

@Component({
  selector: 'app-task-list',
  imports: [InfiniteScrollDirective, TableModule, DatePipe, LabelComponent, RouterLink, Skeleton],
  templateUrl: './task-list.component.html',
  styleUrl: './task-list.component.css',
})
export class TaskListComponent implements OnInit {
  tasks = input.required<TaskSummary[]>();
  dataLoading = input.required<boolean>();
  selectedTask = output<TaskSummary | undefined>();
  loadTasksRequested = output<ListTasksQuery>();
  loadMoreTasksRequested = output<ListTasksQuery>();
  protected readonly taskSortField = TaskSortField;
  private readonly primengAdapter = inject(PrimeNgTableAdapterService);
  private readonly sortRules: TaskSortRule[] = [
    {
      sortField: TaskSortField.ModifiedAt,
      sortDirection: SortDirection.Desc,
    },
  ];
  private readonly query: ListTasksQuery = {
    sort: this.sortRules,
  };

  ngOnInit(): void {
    this.loadTasksRequested.emit(this.query);
  }

  onSelectionChange(task: TaskSummary) {
    this.selectedTask.emit(task);
  }

  rowTrackBy(index: number, item: TaskSummary) {
    return item.id;
  }

  loadTasks(event: TableLazyLoadEvent) {
    if (event.sortField === undefined) {
      this.query.sort = this.sortRules;
    } else {
      this.query.sort = this.primengAdapter.toSortRule(
        event.sortField ?? TaskSortField.ModifiedAt,
        event?.sortOrder ?? -1,
        (field, sortDirection) => {
          return {
            sortField: toTaskSortField(field),
            sortDirection: sortDirection,
          };
        },
      );
    }
    this.loadTasksRequested.emit(this.query);
  }

  loadMoreTasks() {
    this.loadMoreTasksRequested.emit(this.query);
  }

  protected readonly TaskSortField = TaskSortField;
}
