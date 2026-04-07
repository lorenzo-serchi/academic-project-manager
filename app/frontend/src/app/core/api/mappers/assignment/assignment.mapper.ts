/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { AssignmentSummaryDto } from '../../generated/models/assignment-summary-dto';
import { TeamMapper } from '../team/team.mapper';
import { AssignmentSummary } from '../../../../shared/model/assignment/assignment-summary';
import { AssignmentDto } from '../../generated/models/assignment-dto';
import { Assignment } from '../../../../shared/model/assignment/assignment';
import { SpaceMemberMapper } from '../space-member/space-member.mapper';
import { AssignmentScore } from '../../../../shared/model/assignment/assignment-score';
import { AssignmentScoreDto } from '../../generated/models/assignment-score-dto';
import { ListAssignments$Params } from '../../generated/fn/assignments/list-assignments';
import { ListAssignmentsQuery } from '../../../../shared/model/assignment/list-assignments-query';
import { PaginationMapper } from '../pagination.mapper';
import { SortRuleMapper } from '../sort-rule.mapper';
import {
  AssignmentSortFieldDto,
  AssignmentSortRuleDto,
  AssignmentsPageDto,
} from '../../generated/models';
import {
  AssignmentSortField,
  AssignmentSortRule,
} from '../../../../shared/model/assignment/assignment-sort-rule';
import { Page } from '../../../../shared/model/page';
import { LabelMapper } from '../label/label.mapper';

@Injectable({
  providedIn: 'root',
})
export class AssignmentMapper {
  private readonly teamMapper = inject(TeamMapper);
  private readonly spaceMemberMapper = inject(SpaceMemberMapper);
  private readonly labelMapper = inject(LabelMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);

  toDomainPage(pageDto: AssignmentsPageDto): Page<AssignmentSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(assignmentSummaryDto => this.toDomainSummary(assignmentSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(assignmentDto: AssignmentDto): Assignment {
    return {
      id: assignmentDto.id,
      team: this.teamMapper.toDomain(assignmentDto.team),
      advisors: assignmentDto.advisors.map(sm => this.spaceMemberMapper.toDomainSummary(sm)),
      taskId: assignmentDto.taskId,
      taskTitle: assignmentDto.taskTitle,
      createdAt: assignmentDto.createdAt,
      lastActiveAt: assignmentDto.lastActiveAt,
      progress: assignmentDto.progress,
      score: assignmentDto.score ? this.mapScore(assignmentDto.score) : undefined,
      endedAt: assignmentDto.endedAt,
      published: assignmentDto.published,
    };
  }

  private mapScore(scoreDto: AssignmentScoreDto): AssignmentScore {
    return {
      honors: scoreDto.honors,
      value: scoreDto.value,
    };
  }

  toDomainSummary(assignmentSummaryDto: AssignmentSummaryDto): AssignmentSummary {
    return {
      id: assignmentSummaryDto.id,
      taskTitle: assignmentSummaryDto.taskTitle,
      team: this.teamMapper.toDomainSummary(assignmentSummaryDto.team),
      progress: assignmentSummaryDto.progress,
      published: assignmentSummaryDto.published,
      scoreValue: assignmentSummaryDto.score?.value,
      scoreHonors: assignmentSummaryDto.score?.honors,
      lastActiveAt: new Date(assignmentSummaryDto.lastActiveAt),
      labels:
        assignmentSummaryDto.labels != undefined
          ? assignmentSummaryDto.labels.map(l => this.labelMapper.toDomainSummary(l))
          : [],
    };
  }

  toDto(query: ListAssignmentsQuery): ListAssignments$Params {
    return {
      space_id_in: query.space_id_in,
      advisor_in: query.advisor_in,
      label_in: query.label_in,
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      last_active_before: query.last_active_before?.toISOString(),
      last_active_after: query.last_active_after?.toISOString(),
      published: query.published,
      score_gte: query.score_gte,
      score_lt: query.score_lt,
      honors: query.honors,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(
    sortRules: AssignmentSortRule[] | undefined,
  ): AssignmentSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case AssignmentSortField.Progress:
              return AssignmentSortFieldDto.Progress;
            case AssignmentSortField.AssignedAt:
              return AssignmentSortFieldDto.AssignedAt;
            case AssignmentSortField.LastActiveAt:
              return AssignmentSortFieldDto.LastActiveAt;
            case AssignmentSortField.Score:
              return AssignmentSortFieldDto.Score;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
