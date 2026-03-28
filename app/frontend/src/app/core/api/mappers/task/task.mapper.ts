/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { TasksPageDto } from '../../generated/models/tasks-page-dto';
import { TaskSummaryDto } from '../../generated/models/task-summary-dto';
import { AssignmentMapper } from '../assignment/assignment.mapper';
import { LabelMapper } from '../label/label.mapper';
import { ListTasks$Params } from '../../generated/fn/tasks/list-tasks';
import { TaskSortRuleDto } from '../../generated/models/task-sort-rule-dto';
import { SortRuleMapper } from '../sort-rule.mapper';
import { TaskDto, TaskSortFieldDto } from '../../generated/models';
import { PaginationMapper } from '../pagination.mapper';
import { SpaceMemberMapper } from '../space-member/space-member.mapper';
import { TaskSummary } from '../../../../shared/model/task/task-summary';
import { Page } from '../../../../shared/model/page';
import { Task } from '../../../../shared/model/task/task';
import { ListTasksQuery } from '../../../../shared/model/task/list-tasks-query';
import { TaskSortField, TaskSortRule } from '../../../../shared/model/task/task-sort-rule';

@Injectable({
  providedIn: 'root',
})
export class TaskMapper {
  private readonly assignmentMapper = inject(AssignmentMapper);
  private readonly labelMapper = inject(LabelMapper);
  private readonly spaceMemberMapper = inject(SpaceMemberMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);

  toDomainPage(pageDto: TasksPageDto): Page<TaskSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(taskSummaryDto => this.toDomainSummary(taskSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(taskDto: TaskDto): Task {
    return {
      id: taskDto.id,
      title: taskDto.title,
      spaceId: taskDto.spaceId,
      spaceName: taskDto.spaceName,
      statement: taskDto.statement,
      drafted: taskDto.drafted,
      assignment: taskDto.assignment
        ? this.assignmentMapper.toDomainSummary(taskDto.assignment)
        : undefined,
      creator: this.spaceMemberMapper.toDomain(taskDto.creator),
      createdAt: new Date(taskDto.createdAt),
      modifiedAt: new Date(taskDto.modifiedAt),
      labels: taskDto.labels.map(label => this.labelMapper.toDomainSummary(label)),
      userCanRequest: taskDto.userCanRequest,
    };
  }

  toDomainSummary(taskSummaryDto: TaskSummaryDto): TaskSummary {
    return {
      id: taskSummaryDto.id,
      title: taskSummaryDto.title,
      statementSummary: taskSummaryDto.statementSummary,
      spaceId: taskSummaryDto.spaceId,
      spaceName: taskSummaryDto.spaceName,
      assignment: taskSummaryDto.assignment
        ? this.assignmentMapper.toDomainSummary(taskSummaryDto.assignment)
        : undefined,
      createdAt: new Date(taskSummaryDto.createdAt),
      drafted: taskSummaryDto.drafted,
      labels: taskSummaryDto.labels.map(label => this.labelMapper.toDomainSummary(label)),
    };
  }

  toDto(query: ListTasksQuery | undefined): ListTasks$Params | undefined {
    if (query === undefined) return undefined;
    return {
      text_search_query: query.text_search_query,
      archived: query.archived,
      assigned: query.assigned,
      drafted: query.drafted,
      label_id_in: query.label_id_in,
      published: query.published,
      space_id_in: query.space_id_in,
      title_contains: query.title_contains,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: TaskSortRule[] | undefined): TaskSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case TaskSortField.ModifiedAt:
              return TaskSortFieldDto.ModifiedAt;
            case TaskSortField.Title:
              return TaskSortFieldDto.Title;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
