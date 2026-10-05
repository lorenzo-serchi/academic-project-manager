/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AssignmentsPageDto } from '../generated/models/assignments-page-dto';
import { Page } from '../../types/page';
import { Assignment } from '../../types/domain/assignment/assignment';
import { AssignmentResponseDto } from '../generated/models/assignment-response-dto';
import { AssignmentFetchQuery } from '../services/assignment/query/assignment-fetch-query';
import { GetAssignment$Params } from '../generated/functions';
import { AssignmentListQuery } from '../services/assignment/query/assignment-list-query';
import { ListAssignments$Params } from '../generated/fn/assignments/list-assignments';
import { AssignmentScoreDto } from '../generated/models/assignment-score-dto';
import { AssignmentScore } from '../../types/domain/assignment/assignment-score';
import { AssignmentStatusDto } from '../generated/models/assignment-status-dto';
import { AssignmentStatus } from '../../types/domain/assignment/assignment-status';
import { AssignmentCapabilitiesDto } from '../generated/models/assignment-capabilities-dto';
import { AssignmentCapabilities } from '../../types/domain/assignment/assignment-capabilities';
import { AssignmentFetchOptions } from '../services/assignment/query/assignment-fetch-options';
import { AssignmentFetchOptionalField } from '../services/assignment/query/assignment-fetch-optional-field';
import { AssignmentFetchOptionalFieldDto } from '../generated/models/assignment-fetch-optional-field-dto';
import { AssignmentListOptionalField } from '../services/assignment/query/assignment-list-optional-field';
import { AssignmentListOptionalFieldDto } from '../generated/models/assignment-list-optional-field-dto';
import {
  AssignmentSortField,
  AssignmentSortRule,
} from '../services/assignment/query/assignment-sort-rule';
import { AssignmentSortRuleDto } from '../generated/models/assignment-sort-rule-dto';
import { AssignmentSortFieldDto } from '../generated/models/assignment-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toLabelSortRulesDto } from './label-mapping';
import { toDomainTask } from './task-mapping';
import { toDomainTeam } from './team-mapping';
import { toDomainSpaceMemberPage, toSpaceMemberSortRulesDto } from './space-member-mapping';

export function toDomainAssignmentPage(pageDto: AssignmentsPageDto): Page<Assignment> {
  return toDomainPage(pageDto, assignmentDto => toDomainAssignment({ assignment: assignmentDto }));
}

export function toDomainAssignment({
  assignment: assignmentDto,
  capabilities: capabilitiesDto,
}: AssignmentResponseDto): Assignment {
  return {
    id: assignmentDto.id,
    progress: assignmentDto.progress,
    endedAt: assignmentDto.endedAt != null ? new Date(assignmentDto.endedAt) : null,
    score: assignmentDto.score != null ? toDomainScore(assignmentDto.score) : null,
    status: toDomainStatus(assignmentDto.status),
    lastActiveAt: new Date(assignmentDto.lastActiveAt),
    createdAt: new Date(assignmentDto.createdAt),
    spaceId: assignmentDto.spaceId,
    spaceName: assignmentDto.spaceName,
    team: assignmentDto.team !== undefined ? toDomainTeam({ team: assignmentDto.team }) : undefined,
    advisors:
      assignmentDto.advisors !== undefined
        ? toDomainSpaceMemberPage(assignmentDto.advisors)
        : undefined,
    task: assignmentDto.task !== undefined ? toDomainTask({ task: assignmentDto.task }) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainAssignmentCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainAssignmentCapabilities(
  capabilitiesDto: AssignmentCapabilitiesDto,
): AssignmentCapabilities {
  return {
    canCreateProgressReview: toDomainCapability(capabilitiesDto.canCreateProgressReview),
    canCreateTopic: toDomainCapability(capabilitiesDto.canCreateTopic),
    canChangeProgress: toDomainCapability(capabilitiesDto.canChangeProgress),
    canChangeScore: toDomainCapability(capabilitiesDto.canChangeScore),
    canPublish: toDomainCapability(capabilitiesDto.canPublish),
    canUnpublish: toDomainCapability(capabilitiesDto.canUnpublish),
    canAddAdvisors: toDomainCapability(capabilitiesDto.canAddAdvisors),
    canRemoveAdvisors: toDomainCapability(capabilitiesDto.canRemoveAdvisors),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
  };
}

export function toAssignmentFetchDto(fetchQuery: AssignmentFetchQuery): GetAssignment$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toAssignmentListDto(
  listQuery?: AssignmentListQuery,
): ListAssignments$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    space_id_in: listQuery.spaceIdIn,
    advisor_in: listQuery.advisorUserIdIn,
    active: listQuery.active,
    published: listQuery.published,
    created_after: listQuery.createdAfter?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    last_active_before: listQuery.lastActiveBefore?.toISOString(),
    last_active_after: listQuery.lastActiveAfter?.toISOString(),
    score_gte: listQuery.scoreGte,
    score_lt: listQuery.scoreLt,
    honors: listQuery.honors,
    label_in: listQuery.labelIdIn,
    sort: toAssignmentSortRulesDto(listQuery.sortRules),
    sort_labels: toLabelSortRulesDto(listQuery.labelSortRules),
    labels_limit: listQuery.labelsLimit,
    sort_advisors: toSpaceMemberSortRulesDto(listQuery.advisorsSortRules),
    advisors_limit: listQuery.advisorsLimit,
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toAssignmentSortRulesDto(
  sortRules?: AssignmentSortRule[],
): AssignmentSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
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

function toDomainScore(scoreDto: AssignmentScoreDto): AssignmentScore {
  return {
    honors: scoreDto.honors,
    value: scoreDto.value,
  };
}

function toDomainStatus(assignmentStatusDto: AssignmentStatusDto): AssignmentStatus {
  switch (assignmentStatusDto) {
    case AssignmentStatusDto.Active:
      return AssignmentStatus.Active;
    case AssignmentStatusDto.Archived:
      return AssignmentStatus.Archived;
    case AssignmentStatusDto.Published:
      return AssignmentStatus.Published;
  }
}

function toFetchOptionsDto(
  fetchOptions?: AssignmentFetchOptions,
): Omit<GetAssignment$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    sort_advisors: toSpaceMemberSortRulesDto(fetchOptions.advisorsSortRules),
    advisors_limit: fetchOptions.advisorsLimit,
    sort_labels: toLabelSortRulesDto(fetchOptions.labelsSortRules),
    labels_limit: fetchOptions.labelsLimit,
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: AssignmentFetchOptionalField,
): AssignmentFetchOptionalFieldDto {
  switch (optionalField) {
    case AssignmentFetchOptionalField.SpaceId:
      return AssignmentFetchOptionalFieldDto.SpaceId;
    case AssignmentFetchOptionalField.SpaceName:
      return AssignmentFetchOptionalFieldDto.SpaceName;
    case AssignmentFetchOptionalField.Task:
      return AssignmentFetchOptionalFieldDto.Task;
    case AssignmentFetchOptionalField.Team:
      return AssignmentFetchOptionalFieldDto.Team;
    case AssignmentFetchOptionalField.Advisors:
      return AssignmentFetchOptionalFieldDto.Advisors;
    case AssignmentFetchOptionalField.Labels:
      return AssignmentFetchOptionalFieldDto.Labels;
    case AssignmentFetchOptionalField.Capabilities:
      return AssignmentFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(
  optionalField: AssignmentListOptionalField,
): AssignmentListOptionalFieldDto {
  switch (optionalField) {
    case AssignmentListOptionalField.SpaceId:
      return AssignmentListOptionalFieldDto.SpaceId;
    case AssignmentListOptionalField.SpaceName:
      return AssignmentListOptionalFieldDto.SpaceName;
    case AssignmentListOptionalField.Task:
      return AssignmentListOptionalFieldDto.Task;
    case AssignmentListOptionalField.Team:
      return AssignmentListOptionalFieldDto.Team;
    case AssignmentListOptionalField.Advisors:
      return AssignmentListOptionalFieldDto.Advisors;
    case AssignmentListOptionalField.Labels:
      return AssignmentListOptionalFieldDto.Labels;
  }
}
