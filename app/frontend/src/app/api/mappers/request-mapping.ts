/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { RequestsPageDto } from '../generated/models/requests-page-dto';
import { Page } from '../../types/page';
import { Request } from '../../types/domain/request/request';
import { RequestResponseDto } from '../generated/models/request-response-dto';
import { RequestTypeDto } from '../generated/models/request-type-dto';
import { TaskAssignmentRequestDto } from '../generated/models/task-assignment-request-dto';
import { TeamJoinRequestCreationCommand } from '../services/request/command/team-join-request-creation-command';
import { RequestFetchOptions } from '../services/request/query/request-fetch-options';
import { CreateRequest$Params } from '../generated/fn/requests/create-request';
import { TaskAssignmentRequestCreationCommand } from '../services/request/command/task-assignment-request-creation-command';
import { RequestListQuery } from '../services/request/query/request-list-query';
import { ListRequests$Params } from '../generated/fn/requests/list-requests';
import { RequestCapabilitiesDto } from '../generated/models/request-capabilities-dto';
import { RequestCapabilities } from '../../types/domain/request/request-capabilities';
import { GetRequest$Params } from '../generated/functions';
import { RequestFetchOptionalField } from '../services/request/query/request-fetch-optional-field';
import { RequestFetchOptionalFieldDto } from '../generated/models/request-fetch-optional-field-dto';
import { RequestSortField, RequestSortRule } from '../services/request/query/request-sort-rule';
import { RequestSortRuleDto } from '../generated/models/request-sort-rule-dto';
import { RequestSortFieldDto } from '../generated/models/request-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { RequestStatusDto } from '../generated/models/request-status-dto';
import { RequestStatus } from '../../types/domain/request/request-status';
import { RequestType } from '../../types/domain/request/request-type';
import { toDomainUser } from './user-mapping';

export function toDomainRequestPage(pageDto: RequestsPageDto): Page<Request> {
  return toDomainPage(pageDto, requestDto => toDomainRequest({ request: requestDto }));
}

export function toDomainRequest({
  request: requestDto,
  capabilities: capabilitiesDto,
}: RequestResponseDto): Request {
  const baseRequest = {
    id: requestDto.id,
    type: toDomainRequestType(requestDto.type),
    message: requestDto.message,
    requester: toDomainUser({ user: requestDto.requester }),
    spaceId: requestDto.spaceId,
    status: toDomainRequestStatus(requestDto.status),
    createdAt: new Date(requestDto.createdAt),
    capabilities:
      capabilitiesDto !== undefined ? toDomainRequestCapabilities(capabilitiesDto) : undefined,
  };
  switch (requestDto.type) {
    case RequestTypeDto.AssignmentProgressReview:
    case RequestTypeDto.TeamJoin:
    case RequestTypeDto.TeamVerification:
      return { ...baseRequest };
    case RequestTypeDto.TaskAssignment: {
      const taskAssignmentRequestDto = requestDto as TaskAssignmentRequestDto;
      return {
        ...baseRequest,
        teamId: taskAssignmentRequestDto.teamId,
        taskId: taskAssignmentRequestDto.taskId,
        assignmentId: taskAssignmentRequestDto.review?.details.assignmentId,
      };
    }
  }
}

export function toDomainRequestStatus(requestStatusDto: RequestStatusDto): RequestStatus {
  switch (requestStatusDto) {
    case RequestStatusDto.Pending:
      return RequestStatus.Pending;
    case RequestStatusDto.Accepted:
      return RequestStatus.Accepted;
    case RequestStatusDto.Denied:
      return RequestStatus.Denied;
    case RequestStatusDto.Cancelled:
      return RequestStatus.Cancelled;
  }
}

export function toDomainRequestCapabilities(
  capabilitiesDto: RequestCapabilitiesDto,
): RequestCapabilities {
  return {
    canAccept: toDomainCapability(capabilitiesDto.canAccept),
    canDeny: toDomainCapability(capabilitiesDto.canDeny),
  };
}

export function toTeamJoinRequestCreationDto(
  creationCmd: TeamJoinRequestCreationCommand,
  fetchOptions?: RequestFetchOptions,
): CreateRequest$Params {
  return {
    body: {
      type: RequestTypeDto.TeamJoin,
      teamId: creationCmd.teamId,
      message: creationCmd.message,
      publishingConsent: creationCmd.publishingConsent,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTaskAssignmentRequestCreationDto(
  creationCmd: TaskAssignmentRequestCreationCommand,
  fetchOptions?: RequestFetchOptions,
): CreateRequest$Params {
  return {
    body: {
      type: RequestTypeDto.TaskAssignment,
      message: creationCmd.message,
      taskId: creationCmd.taskId,
      teamId: creationCmd.teamId,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toRequestListDto(listQuery?: RequestListQuery): ListRequests$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    requester_name_contains: listQuery.requesterNameContains,
    space_id_in: listQuery?.spaceIdIn,
    target_team_id: listQuery.targetTeamId,
    target_task_id: listQuery.targetTaskId,
    reviewer: listQuery.userIsReviewer,
    requester: listQuery.userIsRequester,
    created_before: listQuery.createdBefore?.toISOString(),
    created_after: listQuery.createdAfter?.toISOString(),
    type_in: listQuery.typeIn ? listQuery.typeIn.map(toRequestTypeDto) : [],
    status: listQuery.status ? toRequestStatusDto(listQuery.status) : undefined,
    reviewed: listQuery.reviewed,
    sort: toRequestSortRulesDto(listQuery.sort),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toRequestSortRulesDto(
  sortRules?: RequestSortRule[],
): RequestSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case RequestSortField.CreatedAt:
            return RequestSortFieldDto.CreatedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toRequestStatusDto(requestStatus: RequestStatus): RequestStatusDto {
  switch (requestStatus) {
    case RequestStatus.Pending:
      return RequestStatusDto.Pending;
    case RequestStatus.Accepted:
      return RequestStatusDto.Accepted;
    case RequestStatus.Denied:
      return RequestStatusDto.Denied;
    case RequestStatus.Cancelled:
      return RequestStatusDto.Cancelled;
  }
}

function toDomainRequestType(requestType: RequestTypeDto): RequestType {
  switch (requestType) {
    case RequestTypeDto.AssignmentProgressReview:
      return RequestType.AssignmentProgressReview;
    case RequestTypeDto.TeamJoin:
      return RequestType.TeamJoin;
    case RequestTypeDto.TaskAssignment:
      return RequestType.TaskAssignment;
    case RequestTypeDto.TeamVerification:
      return RequestType.TeamVerification;
  }
}

function toRequestTypeDto(requestType: RequestType): RequestTypeDto {
  switch (requestType) {
    case RequestType.AssignmentProgressReview:
      return RequestTypeDto.AssignmentProgressReview;
    case RequestType.TeamJoin:
      return RequestTypeDto.TeamJoin;
    case RequestType.TaskAssignment:
      return RequestTypeDto.TaskAssignment;
    case RequestType.TeamVerification:
      return RequestTypeDto.TeamVerification;
  }
}

function toFetchOptionsDto(
  fetchOptions?: RequestFetchOptions,
): Omit<GetRequest$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: RequestFetchOptionalField,
): RequestFetchOptionalFieldDto {
  switch (optionalField) {
    case RequestFetchOptionalField.Capabilities:
      return RequestFetchOptionalFieldDto.Capabilities;
  }
}
