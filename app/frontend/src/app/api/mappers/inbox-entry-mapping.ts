/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UpdatesPageDto } from '../generated/models/updates-page-dto';
import { Page } from '../../types/page';
import { InboxEntry } from '../../types/domain/inbox-entry/inbox-entry';
import { InboxEntryDto } from '../generated/models/inbox-entry-dto';
import { InboxEntryListQuery } from '../services/inbox/query/inbox-entry-list-query';
import { GetInboxEntries$Params } from '../generated/functions';
import { UpdatePayloadDto } from '../generated/models/update-payload-dto';
import { UpdatePayload } from '../../types/domain/inbox-entry/payloads/update-payload';
import { AnnouncementCreatedUpdatePayloadDto } from '../generated/models/announcement-created-update-payload-dto';
import { AssignmentCreatedUpdatePayloadDto } from '../generated/models/assignment-created-update-payload-dto';
import { AssignmentProgressReviewUpdatePayloadDto } from '../generated/models/assignment-progress-review-update-payload-dto';
import { RequestResolvedUpdatePayloadDto } from '../generated/models/request-resolved-update-payload-dto';
import { StudentJoinedSpaceUpdatePayloadDto } from '../generated/models/student-joined-space-update-payload-dto';
import { TaskActionRequestedUpdatePayloadDto } from '../generated/models/task-action-requested-update-payload-dto';
import { TeamActionRequestedUpdatePayloadDto } from '../generated/models/team-action-requested-update-payload-dto';
import { StatusUpdatePayloadDto } from '../generated/models/status-update-payload-dto';
import {
  InboxEntrySortField,
  InboxEntrySortRule,
} from '../services/inbox/query/inbox-entry-sort-rule';
import { InboxEntrySortRuleDto } from '../generated/models/inbox-entry-sort-rule-dto';
import { InboxEntrySortFieldDto } from '../generated/models/inbox-entry-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { UpdateTypeDto } from '../generated/models/update-type-dto';
import { UpdateType } from '../../types/domain/inbox-entry/update-type';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainSpaceRole } from './space-member-mapping';
import { toDomainRequestStatus } from './request-mapping';
import { toDomainUser } from './user-mapping';

export function toDomainInboxEntryPage(pageDto: UpdatesPageDto): Page<InboxEntry> {
  return toDomainPage(pageDto, inboxEntry => toDomainInboxEntry(inboxEntry));
}

export function toDomainInboxEntry(updateDto: InboxEntryDto): InboxEntry {
  return {
    id: updateDto.id,
    seen: updateDto.seen,
    createdAt: new Date(updateDto.createdAt),
    type: toDomainUpdateType(updateDto.type),
    payload: toDomainUpdatePayload(updateDto.payload),
  };
}

export function toInboxEntryListDto(
  listQuery?: InboxEntryListQuery,
): GetInboxEntries$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    types: listQuery.typeIn ? listQuery?.typeIn.map(toUpdateTypeDto) : [],
    seen: listQuery?.seen,
    created_after: listQuery?.createdAfterOrAt?.toISOString(),
    created_before: listQuery?.createdBefore?.toISOString(),
    sort: toInboxEntrySortRulesDto(listQuery?.sortRules),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toInboxEntrySortRulesDto(
  sortRules?: InboxEntrySortRule[],
): InboxEntrySortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case InboxEntrySortField.CreatedAt:
            return InboxEntrySortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}
export function toDomainUpdateType(updateType: UpdateTypeDto): UpdateType {
  switch (updateType) {
    case UpdateTypeDto.SuccessfullyJoinedTeam:
      return UpdateType.SuccessfullyJoinedTeam;
    case UpdateTypeDto.TeamVerificationRequested:
      return UpdateType.TeamVerificationRequested;
    case UpdateTypeDto.TaskAssignmentRequested:
      return UpdateType.TaskAssignmentRequested;
    case UpdateTypeDto.AssignmentProgressReviewRequested:
      return UpdateType.AssignmentProgressReviewRequested;
    case UpdateTypeDto.TeamJoinRequested:
      return UpdateType.TeamJoinRequested;
    case UpdateTypeDto.RequestDenied:
      return UpdateType.RequestDenied;
    case UpdateTypeDto.RequestAccepted:
      return UpdateType.RequestAccepted;
    case UpdateTypeDto.RequestCancelled:
      return UpdateType.RequestCancelled;
    case UpdateTypeDto.TeamVerified:
      return UpdateType.TeamVerified;
    case UpdateTypeDto.AssignmentCreated:
      return UpdateType.AssignmentCreated;
    case UpdateTypeDto.AssignmentProgressReviewed:
      return UpdateType.AssignmentProgressReviewed;
    case UpdateTypeDto.StudentJoinedSpace:
      return UpdateType.StudentJoinedSpace;
    case UpdateTypeDto.AssignmentMilestoneCreated:
      return UpdateType.AssignmentMilestoneCreated;
    case UpdateTypeDto.TopicCreated:
      return UpdateType.TopicCreated;
    case UpdateTypeDto.ResourceCreated:
      return UpdateType.ResourceCreated;
    case UpdateTypeDto.AnnouncementCreated:
      return UpdateType.AnnouncementCreated;
  }
}

export function toUpdateTypeDto(updateType: UpdateType): UpdateTypeDto {
  switch (updateType) {
    case UpdateType.SuccessfullyJoinedTeam:
      return UpdateTypeDto.SuccessfullyJoinedTeam;
    case UpdateType.TeamVerificationRequested:
      return UpdateTypeDto.TeamVerificationRequested;
    case UpdateType.TaskAssignmentRequested:
      return UpdateTypeDto.TaskAssignmentRequested;
    case UpdateType.AssignmentProgressReviewRequested:
      return UpdateTypeDto.AssignmentProgressReviewRequested;
    case UpdateType.TeamJoinRequested:
      return UpdateTypeDto.TeamJoinRequested;
    case UpdateType.RequestDenied:
      return UpdateTypeDto.RequestDenied;
    case UpdateType.RequestAccepted:
      return UpdateTypeDto.RequestAccepted;
    case UpdateType.RequestCancelled:
      return UpdateTypeDto.RequestCancelled;
    case UpdateType.TeamVerified:
      return UpdateTypeDto.TeamVerified;
    case UpdateType.AssignmentCreated:
      return UpdateTypeDto.AssignmentCreated;
    case UpdateType.AssignmentProgressReviewed:
      return UpdateTypeDto.AssignmentProgressReviewed;
    case UpdateType.StudentJoinedSpace:
      return UpdateTypeDto.StudentJoinedSpace;
    case UpdateType.AssignmentMilestoneCreated:
      return UpdateTypeDto.AssignmentMilestoneCreated;
    case UpdateType.TopicCreated:
      return UpdateTypeDto.TopicCreated;
    case UpdateType.ResourceCreated:
      return UpdateTypeDto.ResourceCreated;
    case UpdateType.AnnouncementCreated:
      return UpdateTypeDto.AnnouncementCreated;
  }
}

// FIXME [maintainability] the 'type' of the updates are hardcoded as I couldn't find a way
//  to generate it with the API client generator (ng-openapi-gen)
function toDomainUpdatePayload(updatePayload: UpdatePayloadDto): UpdatePayload | undefined {
  if (updatePayload.type === 'announcement_created_payload') {
    const dto = updatePayload as AnnouncementCreatedUpdatePayloadDto;
    return {
      announcementTitle: dto.announcementTitle,
      spaceName: dto.spaceName,
      spaceId: dto.spaceId,
    };
  } else if (updatePayload.type === 'assignment_created_payload') {
    const dto = updatePayload as AssignmentCreatedUpdatePayloadDto;
    return {
      assignmentId: dto.assignmentId,
      taskTitle: dto.taskTitle,
      spaceId: dto.spaceId,
      spaceName: dto.spaceName,
    };
  } else if (updatePayload.type === 'assignment_progress_reviewed_payload') {
    const dto = updatePayload as AssignmentProgressReviewUpdatePayloadDto;
    return {
      reviewId: dto.reviewId,
      taskTitle: dto.taskTitle,
      assignmentId: dto.assignmentId,
      progress: dto.progress,
    };
  } else if (updatePayload.type === 'request_resolved_payload') {
    const dto = updatePayload as RequestResolvedUpdatePayloadDto;
    return {
      requestId: dto.requestId,
      requester: toDomainUser({ user: dto.requester }),
      status: toDomainRequestStatus(dto.status),
      spaceId: dto.spaceId,
      spaceName: dto.spaceName,
    };
  } else if (updatePayload.type === 'student_joined_space_payload') {
    const dto = updatePayload as StudentJoinedSpaceUpdatePayloadDto;
    return {
      role: toDomainSpaceRole(dto.role),
      spaceMemberId: dto.spaceMemberId,
      spaceName: dto.spaceName,
      spaceId: dto.spaceId,
      student: toDomainUser({ user: dto.student }),
    };
  } else if (updatePayload.type === 'task_action_requested_payload') {
    const dto = updatePayload as TaskActionRequestedUpdatePayloadDto;
    return {
      requestId: dto.requestId,
      requester: toDomainUser({ user: dto.requester }),
      spaceName: dto.spaceName,
      spaceId: dto.spaceId,
      taskTitle: dto.taskTitle,
      taskId: dto.taskId,
    };
  } else if (updatePayload.type === 'team_action_requested_payload') {
    const dto = updatePayload as TeamActionRequestedUpdatePayloadDto;
    return {
      requestId: dto.requestId,
      teamId: dto.teamId,
      requester: toDomainUser({ user: dto.requester }),
      spaceId: dto.spaceId,
      spaceName: dto.spaceName,
    };
  } else if (updatePayload.type === 'team_payload') {
    const dto = updatePayload as StatusUpdatePayloadDto;
    return {
      teamId: dto.teamId,
      spaceId: dto.spaceId,
      spaceName: dto.spaceName,
    };
  } else {
    return undefined;
  }
}
