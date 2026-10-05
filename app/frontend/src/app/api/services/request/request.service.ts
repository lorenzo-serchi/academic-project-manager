/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { CreateRequest$Params } from '../../generated/fn/requests/create-request';
import { map, Observable } from 'rxjs';
import { Request } from '../../../types/domain/request/request';
import { TeamJoinRequestCreationCommand } from './command/team-join-request-creation-command';
import { TaskAssignmentRequestCreationCommand } from './command/task-assignment-request-creation-command';
import { RequestListQuery } from './query/request-list-query';
import { Page } from '../../../types/page';
import { listRequests, ListRequests$Params } from '../../generated/fn/requests/list-requests';
import { RequestReviewDecisionTypeDto } from '../../generated/models/request-review-decision-type-dto';
import { RequestTypeDto } from '../../generated/models/request-type-dto';
import { TaskAssignmentRequest } from '../../../types/domain/request/task-assignment-request';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { Api } from '../../generated/api';
import { createRequest, reviewRequest } from '../../generated/functions';
import {
  toDomainRequest,
  toDomainRequestPage,
  toRequestListDto,
  toTaskAssignmentRequestCreationDto,
  toTeamJoinRequestCreationDto,
} from '../../mappers/request-mapping';

@Injectable({
  providedIn: 'root',
})
export class RequestService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly messageMaxLength =
    openApiSpec.components.schemas.RequestCreation.properties.message.maxLength;
  private readonly api = inject(Api);

  requestTeamVerification(teamId: string, message: string): Observable<Request> {
    return this.api
      .invoke(createRequest, {
        body: {
          type: RequestTypeDto.TeamVerification,
          teamId: teamId,
          message: message,
        },
      })
      .pipe(map(toDomainRequest));
  }

  requestTeamJoin(request: TeamJoinRequestCreationCommand): Observable<Request> {
    const params: CreateRequest$Params = toTeamJoinRequestCreationDto(request);
    return this.api.invoke(createRequest, params).pipe(map(toDomainRequest));
  }

  requestTaskAssignment(request: TaskAssignmentRequestCreationCommand): Observable<Request> {
    const params: CreateRequest$Params = toTaskAssignmentRequestCreationDto(request);
    return this.api.invoke(createRequest, params).pipe(map(toDomainRequest));
  }

  reviewTaskAssignmentRequest(
    id: string,
    accept: boolean,
    reasonOfDenial?: string,
  ): Observable<TaskAssignmentRequest> {
    return this.acceptRequest(
      RequestTypeDto.TaskAssignment,
      id,
      accept,
      reasonOfDenial,
    ) as Observable<TaskAssignmentRequest>;
  }

  reviewTeamJoinRequest(id: string, accept: boolean, reasonOfDenial?: string): Observable<Request> {
    return this.acceptRequest(RequestTypeDto.TeamJoin, id, accept, reasonOfDenial);
  }

  reviewTeamVerificationRequest(
    id: string,
    accept: boolean,
    reasonOfDenial?: string,
  ): Observable<Request> {
    return this.acceptRequest(RequestTypeDto.TeamVerification, id, accept, reasonOfDenial);
  }

  listRequests(listQuery?: RequestListQuery): Observable<Page<Request>> {
    const params: ListRequests$Params | undefined = toRequestListDto(listQuery);
    return this.api.invoke(listRequests, params).pipe(map(toDomainRequestPage));
  }

  private acceptRequest(
    type: RequestTypeDto,
    id: string,
    accept: boolean,
    reasonOfDenial?: string,
  ) {
    return this.api
      .invoke(reviewRequest, {
        id: id,
        body: {
          type: type,
          decisionType: accept
            ? RequestReviewDecisionTypeDto.Accept
            : RequestReviewDecisionTypeDto.Deny,
          reasonOfDenial: accept ? undefined : reasonOfDenial,
        },
      })
      .pipe(map(toDomainRequest));
  }
}
