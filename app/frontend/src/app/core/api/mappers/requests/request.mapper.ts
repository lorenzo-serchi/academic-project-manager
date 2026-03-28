import { inject, Injectable } from '@angular/core';
import { CreateRequest$Params } from '../../generated/fn/requests/create-request';
import { RequestCreation } from '../../../../shared/model/request-creation';
import { RequestDto } from '../../generated/models/request-dto';
import { AppRequest } from '../../../../shared/model/request/app-request';
import { UserMapper } from '../user/user.mapper';
import { RequestStatusDto } from '../../generated/models/request-status-dto';
import { RequestStatus } from '../../../../shared/model/request/request-status';

@Injectable({
  providedIn: 'root',
})
export class RequestMapper {
  private readonly userMapper = inject(UserMapper);

  toTaskAssignmentRequestCreationDto(requestCreation: RequestCreation): CreateRequest$Params {
    return {
      body: {
        // FIXME [maintainability] the 'type' of the request is hardcoded as I couldn't find a way
        // to generate it with the API stub generator (ng-openapi-gen)
        type: 'task_assignment',
        message: requestCreation.message,
        taskId: requestCreation.taskId,
        teamId: requestCreation.teamId,
      },
    };
  }

  toDomain(requestDto: RequestDto): AppRequest {
    return {
      id: requestDto.id,
      type: requestDto.type,
      message: requestDto.message,
      requester: this.userMapper.toDomainSummary(requestDto.requester),
      spaceId: requestDto.spaceId,
      status: this.toRequestStatus(requestDto.status),
      createdAt: new Date(requestDto.createdAt),
    };
  }

  private toRequestStatus(requestStatusDto: RequestStatusDto): RequestStatus {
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
}
