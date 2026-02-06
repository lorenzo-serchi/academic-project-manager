/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { TasksApi } from '../../api/generated/services';
import { map, Observable } from 'rxjs';
import { TaskMapper } from '../../api/mappers/task/task.mapper';
import { ListTasks$Params } from '../../api/generated/fn/tasks/list-tasks';
import { ListTasksQuery } from '../../../shared/model/task/list-tasks-query';
import { Page } from '../../../shared/model/page';
import { TaskSummary } from '../../../shared/model/task/task-summary';
import { Task } from '../../../shared/model/task/task';

@Injectable({
  providedIn: 'root',
})
export class TasksService {
  private readonly tasksApi = inject(TasksApi);
  private readonly taskMapper = inject(TaskMapper);

  listTasks(query: ListTasksQuery): Observable<Page<TaskSummary>> {
    const params: ListTasks$Params | undefined = this.taskMapper.toDto(query);
    return this.tasksApi.listTasks(params).pipe(
      map(tasksPageDto => {
        return this.taskMapper.toDomainPage(tasksPageDto);
      }),
    );
  }

  getTask(id: string): Observable<Task> {
    return this.tasksApi
      .getTask({ id: id })
      .pipe(map(taskDto => this.taskMapper.toDomain(taskDto)));
  }
}
