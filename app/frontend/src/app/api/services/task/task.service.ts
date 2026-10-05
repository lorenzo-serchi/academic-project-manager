/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { listTasks, ListTasks$Params } from '../../generated/fn/tasks/list-tasks';
import { TaskListQuery } from './query/task-list-query';
import { Page } from '../../../types/page';
import { Task } from '../../../types/domain/task/task';
import { TaskCreationCommand } from './command/task-creation-command';
import { createTask, CreateTask$Params } from '../../generated/fn/tasks/create-task';
import { TaskUpdateCommand } from './command/task-update-command';
import { updateTask, UpdateTask$Params } from '../../generated/fn/tasks/update-task';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { TaskFetchOptions } from './query/task-fetch-options';
import {
  addLabelToTask,
  getTask,
  GetTask$Params,
  removeLabelFromTask,
} from '../../generated/functions';
import { TaskFetchQuery } from './query/task-fetch-query';
import { Api } from '../../generated/api';
import {
  toDomainTask,
  toDomainTaskPage,
  toTaskCreationDto,
  toTaskFetchDto,
  toTaskListDto,
  toTaskUpdateDto,
} from '../../mappers/task-mapping';

@Injectable({
  providedIn: 'root',
})
export class TaskService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly titleMaxLength =
    openApiSpec.components.schemas.TaskCreation.properties.title.maxLength;
  public static readonly statementMaxLength =
    openApiSpec.components.schemas.TaskCreation.properties.statement.maxLength;
  private readonly api = inject(Api);

  createTask(creationCmd: TaskCreationCommand, fetchOptions?: TaskFetchOptions): Observable<Task> {
    const params: CreateTask$Params = toTaskCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createTask, params).pipe(map(toDomainTask));
  }

  updateTask(
    id: string,
    updateCmd: TaskUpdateCommand,
    fetchOptions?: TaskFetchOptions,
  ): Observable<Task> {
    const params: UpdateTask$Params = toTaskUpdateDto(id, updateCmd, fetchOptions);
    return this.api.invoke(updateTask, params).pipe(map(toDomainTask));
  }

  addLabelToTask(taskId: string, labelId: string): Observable<void> {
    return this.api.invoke(addLabelToTask, { id: taskId, body: { labelId: labelId } });
  }

  removeLabelFromTask(taskId: string, labelId: string): Observable<void> {
    return this.api.invoke(removeLabelFromTask, { taskId: taskId, labelId: labelId });
  }

  listTasks(listQuery: TaskListQuery): Observable<Page<Task>> {
    const params: ListTasks$Params | undefined = toTaskListDto(listQuery);
    return this.api.invoke(listTasks, params).pipe(map(toDomainTaskPage));
  }

  getTask(fetchQuery: TaskFetchQuery): Observable<Task> {
    const params: GetTask$Params = toTaskFetchDto(fetchQuery);
    return this.api.invoke(getTask, params).pipe(map(toDomainTask));
  }
}
