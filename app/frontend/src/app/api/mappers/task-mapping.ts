/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TasksPageDto } from '../generated/models/tasks-page-dto';
import { Page } from '../../types/page';
import { Task } from '../../types/domain/task/task';
import { TaskResponseDto } from '../generated/models/task-response-dto';
import { TaskCreationCommand } from '../services/task/command/task-creation-command';
import { TaskFetchOptions } from '../services/task/query/task-fetch-options';
import { CreateTask$Params } from '../generated/fn/tasks/create-task';
import { TaskUpdateCommand } from '../services/task/command/task-update-command';
import { UpdateTask$Params } from '../generated/fn/tasks/update-task';
import { TaskFetchQuery } from '../services/task/query/task-fetch-query';
import { GetTask$Params } from '../generated/functions';
import { TaskListQuery } from '../services/task/query/task-list-query';
import { ListTasks$Params } from '../generated/fn/tasks/list-tasks';
import { TaskStatus } from '../../types/domain/task/task-status';
import { TaskCapabilitiesDto } from '../generated/models/task-capabilities-dto';
import { TaskCapabilities } from '../../types/domain/task/task-capabilities';
import { TaskFetchOptionalField } from '../services/task/query/task-fetch-optional-field';
import { TaskFetchOptionalFieldDto } from '../generated/models/task-fetch-optional-field-dto';
import { TaskListOptionalField } from '../services/task/query/task-list-optional-field';
import { TaskListOptionalFieldDto } from '../generated/models/task-list-optional-field-dto';
import { TaskSortField, TaskSortRule } from '../services/task/query/task-sort-rule';
import { TaskSortRuleDto } from '../generated/models/task-sort-rule-dto';
import { toDomainAssignment } from './assignment-mapping';
import { toDomainSpaceMember } from './space-member-mapping';
import { toDomainLabelPage, toLabelSortRulesDto } from './label-mapping';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { TaskSortFieldDto, TaskStatusDto } from '../generated/models';
import { toSortRuleDto } from './util/sort-rule-mapping';

export function toDomainTaskPage(pageDto: TasksPageDto): Page<Task> {
  return toDomainPage(pageDto, taskDto => toDomainTask({ task: taskDto }));
}

export function toDomainTask({
  task: taskDto,
  capabilities: capabilitiesDto,
}: TaskResponseDto): Task {
  return {
    id: taskDto.id,
    title: taskDto.title,
    statement: taskDto.statement,
    status: toDomainTaskStatus(taskDto.status),
    createdAt: new Date(taskDto.createdAt),
    modifiedAt: taskDto.modifiedAt !== null ? new Date(taskDto.modifiedAt) : null,
    pendingRequestsCount: taskDto.pendingRequestsCount,
    creator:
      taskDto.creator !== undefined
        ? toDomainSpaceMember({ spaceMember: taskDto.creator })
        : undefined,
    assignment: taskDto.assignment
      ? toDomainAssignment({ assignment: taskDto.assignment })
      : undefined,
    spaceId: taskDto.spaceId,
    spaceName: taskDto.spaceName,
    labels: taskDto.labels !== undefined ? toDomainLabelPage(taskDto.labels) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainTaskCapabilities(capabilitiesDto) : undefined,
  };
}

function toDomainTaskStatus(taskStatusDto: TaskStatusDto): TaskStatus {
  switch (taskStatusDto) {
    case TaskStatusDto.Drafted:
      return TaskStatus.Drafted;
    case TaskStatusDto.Unassigned:
      return TaskStatus.Unassigned;
    case TaskStatusDto.Assigned:
      return TaskStatus.Assigned;
  }
}

export function toDomainTaskCapabilities(capabilitiesDto: TaskCapabilitiesDto): TaskCapabilities {
  return {
    canChangeTitle: toDomainCapability(capabilitiesDto.canChangeTitle),
    canChangeStatement: toDomainCapability(capabilitiesDto.canChangeStatement),
    canDraft: toDomainCapability(capabilitiesDto.canDraft),
    canUnDraft: toDomainCapability(capabilitiesDto.canUnDraft),
    canRequest: toDomainCapability(capabilitiesDto.canRequest),
    canAddLabels: toDomainCapability(capabilitiesDto.canAddLabels),
    canRemoveLabels: toDomainCapability(capabilitiesDto.canRemoveLabels),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
    canAssign: toDomainCapability(capabilitiesDto.canAssign),
  };
}

export function toTaskCreationDto(
  creationCmd: TaskCreationCommand,
  fetchOptions?: TaskFetchOptions,
): CreateTask$Params {
  return {
    body: {
      spaceId: creationCmd.spaceId,
      title: creationCmd.title,
      statement: creationCmd.statement,
      drafted: creationCmd.drafted,
      labelIds: creationCmd.labelIds,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTaskUpdateDto(
  id: string,
  updateCmd: TaskUpdateCommand,
  fetchOptions?: TaskFetchOptions,
): UpdateTask$Params {
  return {
    id: id,
    body: updateCmd,
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTaskFetchDto(fetchQuery: TaskFetchQuery): GetTask$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toTaskListDto(listQuery?: TaskListQuery): ListTasks$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    text_search_query: listQuery.textSearchQuery,
    pending_request: listQuery.hasPendingRequest,
    creator_user_id: listQuery.creatorUserId,
    archived: listQuery.archived,
    assigned: listQuery.assigned,
    drafted: listQuery.drafted,
    label_id_in: listQuery.labelIdIn,
    published: listQuery.published,
    space_id_in: listQuery.spaceIdIn,
    title_contains: listQuery.titleContains,
    sort: toTaskSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    sort_labels: toLabelSortRulesDto(listQuery.labelSortRules),
    labels_limit: listQuery.labelsLimit,
    statement_summary_cutoff: listQuery.statementSummaryCutoff,
    statement_headline_min_words: listQuery.statementHeadlineOptions?.headlineMinWords,
    statement_headline_max_words: listQuery.statementHeadlineOptions?.headlineMaxWords,
    statement_headline_max_fragments: listQuery.statementHeadlineOptions?.headlineMaxFragments,
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toTaskSortRulesDto(sortRules?: TaskSortRule[]): TaskSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case TaskSortField.ModifiedAt:
            return TaskSortFieldDto.ModifiedAt;
          case TaskSortField.Title:
            return TaskSortFieldDto.Title;
          case TaskSortField.PendingRequests:
            return TaskSortFieldDto.PendingRequests;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toFetchOptionsDto(
  fetchOptions?: TaskFetchOptions,
): Omit<GetTask$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
    sort_labels: toLabelSortRulesDto(fetchOptions.labelsSortRules),
    labels_limit: fetchOptions.labelsLimit,
  };
}

function toFetchOptionalFieldDto(optionalField: TaskFetchOptionalField): TaskFetchOptionalFieldDto {
  switch (optionalField) {
    case TaskFetchOptionalField.Creator:
      return TaskFetchOptionalFieldDto.Creator;
    case TaskFetchOptionalField.Assignment:
      return TaskFetchOptionalFieldDto.Assignment;
    case TaskFetchOptionalField.SpaceId:
      return TaskFetchOptionalFieldDto.SpaceId;
    case TaskFetchOptionalField.SpaceName:
      return TaskFetchOptionalFieldDto.SpaceName;
    case TaskFetchOptionalField.Labels:
      return TaskFetchOptionalFieldDto.Labels;
    case TaskFetchOptionalField.Capabilities:
      return TaskFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(optionalField: TaskListOptionalField): TaskListOptionalFieldDto {
  switch (optionalField) {
    case TaskListOptionalField.Creator:
      return TaskListOptionalFieldDto.Creator;
    case TaskListOptionalField.Assignment:
      return TaskListOptionalFieldDto.Assignment;
    case TaskListOptionalField.SpaceId:
      return TaskListOptionalFieldDto.SpaceId;
    case TaskListOptionalField.SpaceName:
      return TaskListOptionalFieldDto.SpaceName;
    case TaskListOptionalField.Labels:
      return TaskListOptionalFieldDto.Labels;
  }
}
