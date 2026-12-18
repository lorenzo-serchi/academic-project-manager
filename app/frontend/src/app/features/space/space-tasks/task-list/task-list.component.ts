/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, input, OnInit, output, Signal, signal } from '@angular/core';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { TableModule } from 'primeng/table';
import { LabelComponent } from '../../../../shared/components/domain/label/label.component';
import { Card } from 'primeng/card';
import { DompurifyPipe } from '../../../../shared/pipes/dompurify.pipe';
import { Label } from '../../../../types/domain/label/label';
import { RouterLink } from '@angular/router';
import { Task } from '../../../../types/domain/task/task';
import { TaskListQuery } from '../../../../api/services/task/query/task-list-query';
import { TaskService } from '../../../../api/services/task/task.service';
import { LayoutService } from '../../../../core/services/layout/layout.service';
import { SearchBarComponent } from '../../../../shared/components/util/search-bar/search-bar.component';
import { TaskListOptionalField } from '../../../../api/services/task/query/task-list-optional-field';
import { Button } from 'primeng/button';
import { Badge } from 'primeng/badge';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { FloatLabel } from 'primeng/floatlabel';
import { Select, SelectChangeEvent } from 'primeng/select';
import { SortDirection } from '../../../../types/sort-direction';
import { TaskSortField, TaskSortRule } from '../../../../api/services/task/query/task-sort-rule';
import { FormsModule } from '@angular/forms';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { TaskCreationDialogComponent } from '../task-creation-dialog/task-creation-dialog.component';
import { RoleService } from '../../../../core/services/auth/roles/role.service';
import { TaskStatus } from '../../../../types/domain/task/task-status';
import { Panel } from 'primeng/panel';

type TaskStatusFilter = 'all' | 'available' | 'assigned' | 'drafted' | 'requested';

// TODO [feature] add active filters to the URL instead of in local storage

@Component({
  selector: 'app-task-list',
  imports: [
    InfiniteScrollDirective,
    TableModule,
    LabelComponent,
    Card,
    DompurifyPipe,
    RouterLink,
    SearchBarComponent,
    Badge,
    Button,
    FloatLabel,
    Select,
    FormsModule,
    TaskCreationDialogComponent,
    Panel,
  ],
  templateUrl: './task-list.component.html',
  styleUrl: './task-list.component.css',
})
export class TaskListComponent implements OnInit {
  public readonly selectedTask = input<Task | undefined>(undefined);
  public readonly splitView = input<boolean>(true);
  public readonly selectedTaskChange = output<Task | undefined>();
  protected readonly screen = inject(LayoutService);
  protected readonly TaskStatus = TaskStatus;
  protected readonly MaterialSymbol = MaterialSymbol;

  protected readonly tasks = signal<Task[]>([]);
  // task creation
  protected readonly userCanCreateTasks = computed(
    () =>
      this.space()?.capabilities?.canCreateDraftedTask?.value ||
      this.space()?.capabilities?.canCreateNonDraftedTask?.value,
  );
  protected taskCreationFormVisible = false;
  protected readonly activeTaskStatusFilter = signal<TaskStatusFilter>('all');
  // sorting
  protected readonly selectedSortRule = signal<TaskSortRule>({
    sortField: TaskSortField.ModifiedAt,
    sortDirection: SortDirection.Desc,
  });
  protected readonly sortingOptions = Object.values(TaskSortField);
  private readonly taskService = inject(TaskService);
  private readonly roleService = inject(RoleService);
  // task state filter
  protected readonly availableTaskStatusFilters: Signal<TaskStatusFilter[]> = computed(() =>
    this.roleService.isProfessor() || this.roleService.isAdmin()
      ? ['all', 'available', 'assigned', 'drafted', 'requested']
      : ['all', 'available', 'drafted'],
  );
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  // inputs & outputs
  public readonly space = this.activeSpaceStore.space;
  // query
  private readonly taskListQuery: Signal<TaskListQuery>;
  private readonly cursor = signal<string | undefined>(undefined);
  // text search filter
  private readonly textSearchQuery = signal<string | undefined>(undefined);
  // labels filter
  private readonly labelFilter = signal<Map<string, Label>>(new Map());
  protected readonly labelsFilteringBy = computed(() => Array.from(this.labelFilter().values()));
  // statement options
  private readonly splitViewStatementHeadlineMinWords = 1;
  private readonly splitViewStatementHeadlineMaxWords = 20;
  private readonly splitViewStatementHeadlineMaxFragments = 1;
  private readonly splitViewStatementSummaryCutoff = 250;
  private readonly fullViewStatementHeadlineMinWords = 1;
  private readonly fullViewStatementHeadlineMaxWords = 40;
  private readonly fullViewStatementHeadlineMaxFragments = 5;
  private readonly fullViewStatementSummaryCutoff = 500;
  private readonly statementHeadlineMinWords = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewStatementHeadlineMinWords
      : this.fullViewStatementHeadlineMinWords,
  );
  private readonly statementHeadlineMaxWords = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewStatementHeadlineMaxWords
      : this.fullViewStatementHeadlineMaxWords,
  );
  private readonly statementHeadlineMaxFragments = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewStatementHeadlineMaxFragments
      : this.fullViewStatementHeadlineMaxFragments,
  );
  private readonly statementSummaryCutoff = computed(() =>
    this.splitView() ? this.splitViewStatementSummaryCutoff : this.fullViewStatementSummaryCutoff,
  );

  constructor() {
    if (this.roleService.isProfessor()) {
      this.activeTaskStatusFilter.set('requested');
    } else {
      this.activeTaskStatusFilter.set('available');
    }
    this.taskListQuery = computed(() => {
      const statusFilters = (() => {
        switch (this.activeTaskStatusFilter()) {
          case 'all':
            return {};
          case 'available':
            return {
              drafted: false,
              assigned: false,
            };
          case 'assigned':
            return {
              assigned: true,
            };
          case 'drafted':
            return {
              drafted: true,
            };
          case 'requested':
            return {
              hasPendingRequest: true,
            };
        }
      })();
      return {
        ...statusFilters,
        textSearchQuery: this.textSearchQuery(),
        labelIdIn: Array.from(this.labelFilter().keys()),
        spaceIdIn: [this.space()?.id ?? ''],
        statementSummaryCutoff: this.statementSummaryCutoff(),
        statementHeadlineOptions: {
          headlineMinWords: this.statementHeadlineMinWords(),
          headlineMaxWords: this.statementHeadlineMaxWords(),
          headlineMaxFragments: this.statementHeadlineMaxFragments(),
        },
        sortRules: this.selectedSortRule() !== undefined ? [this.selectedSortRule()] : undefined,
        fieldsToInclude: [TaskListOptionalField.Labels],
        limit: 20,
        cursor: this.cursor(),
      };
    });
  }

  ngOnInit(): void {
    this.activeSpaceStore.requireFields([
      'canCreateNonDraftedTask_capability',
      'canCreateDraftedTask_capability',
    ]);
    this.loadTasks();
  }

  // TODO [ux] [api] if the (complete) statistics are unauthorized for the user (they are if the
  //  user is not the organizer/admin), then offer in the api a way to do a count(*) for the ones
  //  the user is authorized to view
  protected getTaskStats(status: TaskStatusFilter): number | undefined {
    switch (status) {
      case 'assigned':
        return this.space()?.statistics?.tasks?.assigned;
      case 'available':
        return this.space()?.statistics?.tasks?.available;
      case 'drafted':
        return this.space()?.statistics?.tasks?.drafted;
      case 'requested':
        return this.space()?.statistics?.tasks?.requested;
      default:
        return undefined;
    }
  }

  protected applyStatusFilter(statusFilter: TaskStatusFilter): void {
    this.activeTaskStatusFilter.set(statusFilter);
    this.loadTasks();
  }

  protected applyTextSearchQuery(textSearchQuery: string) {
    this.textSearchQuery.set(textSearchQuery);
    this.loadTasks();
  }

  protected applySortCriteria(selectChangeEvent: SelectChangeEvent): void {
    const sortField = selectChangeEvent.value as TaskSortField;
    if (sortField !== undefined) {
      this.selectedSortRule.set({
        sortField: sortField,
        sortDirection: (() => {
          switch (sortField) {
            case TaskSortField.PendingRequests:
              return SortDirection.Desc;
            case TaskSortField.ModifiedAt:
              return SortDirection.Asc;
            case TaskSortField.Title:
              return SortDirection.Desc;
          }
        })(),
      });
      this.loadTasks();
    }
  }

  protected addLabelFilter(label: Label) {
    if (!this.labelFilter().has(label.id)) {
      this.labelFilter.update(currLabelFilter => {
        currLabelFilter.set(label.id, label);
        return structuredClone(currLabelFilter);
      });
      this.loadTasks();
    }
  }

  protected removeLabelFilter(label: Label) {
    if (this.labelFilter().has(label.id)) {
      this.labelFilter.update(currLabelFilter => {
        currLabelFilter.delete(label.id);
        return structuredClone(currLabelFilter);
      });
      this.loadTasks();
    }
  }

  protected toggleSelection(task: Task) {
    if (this.selectedTask()?.id === task.id) {
      this.selectedTaskChange.emit(undefined);
    } else {
      this.selectedTaskChange.emit(task);
    }
  }

  protected loadMoreTasks() {
    const taskListQuery = this.taskListQuery();
    if (taskListQuery.cursor) {
      this.taskService.listTasks(taskListQuery).subscribe(tasksPage => {
        this.tasks.update(currTasks => {
          currTasks.push(...(tasksPage.items ?? []));
          return currTasks;
        });
        this.cursor.set(tasksPage.nextCursor);
      });
    }
  }

  private loadTasks() {
    this.cursor.set(undefined);
    this.taskService.listTasks(this.taskListQuery()).subscribe(tasksPage => {
      this.tasks.set(tasksPage.items ?? []);
      this.cursor.set(tasksPage.nextCursor);
    });
  }
}
