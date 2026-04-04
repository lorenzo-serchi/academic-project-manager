import { inject, Injectable } from '@angular/core';
import { Update } from '../../../../shared/model/inbox/update';
import { Page } from '../../../../shared/model/page';
import { ListUpdatesQuery } from '../../../../shared/model/inbox/list-updates-query';
import { GetUpdates$Params } from '../../generated/fn/inbox/get-updates';
import { UpdatesPageDto } from '../../generated/models/updates-page-dto';
import { UpdateDto } from '../../generated/models/update-dto';
import { PaginationMapper } from '../pagination.mapper';
import { UpdateSortRuleDto } from '../../generated/models/update-sort-rule-dto';
import { UpdateSortField, UpdateSortRule } from '../../../../shared/model/inbox/update-sort-rule';
import { SortRuleMapper } from '../sort-rule.mapper';
import {
  AssignmentProgressReviewUpdatePayloadDto,
  RequestResolvedUpdatePayloadDto,
  StatusUpdatePayloadDto,
  StudentJoinedSpaceUpdatePayloadDto,
  TaskActionRequestedUpdatePayloadDto,
  TeamActionRequestedUpdatePayloadDto,
  UpdatePayloadDto,
  UpdateSortFieldDto,
} from '../../generated/models';
import { UpdatePayload } from '../../../../shared/model/inbox/payloads/update-payload';
import { UserMapper } from '../user/user.mapper';
import { RequestStatusMapper } from '../requests/request-status.mapper';
import { SpaceRoleMapper } from '../space-member/space-role.mapper';
import { UpdateTypeMapper } from './update-type.mapper';
import { AssignmentCreatedUpdatePayloadDto } from '../../generated/models/assignment-created-update-payload-dto';

@Injectable({
  providedIn: 'root',
})
export class UpdateMapper {
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  private readonly userMapper = inject(UserMapper);
  private readonly requestStatusMapper = inject(RequestStatusMapper);
  private readonly spaceRoleMapper = inject(SpaceRoleMapper);
  private readonly updateTypeMapper = inject(UpdateTypeMapper);

  toDomainPage(pageDto: UpdatesPageDto): Page<Update> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(updateDto => this.toDomain(updateDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(updateDto: UpdateDto): Update {
    return {
      id: updateDto.id,
      type: this.updateTypeMapper.toDomain(updateDto.type),
      payload: this.mapUpdatePayload(updateDto.payload),
      seen: updateDto.seen,
      createdAt: new Date(updateDto.createdAt),
    };
  }

  toDto(query: ListUpdatesQuery | undefined): GetUpdates$Params | undefined {
    if (query === undefined) return undefined;
    return {
      type: query?.type,
      seen: query?.seen,
      created_after: query?.created_after?.toISOString(),
      created_before: query?.created_before?.toISOString(),
      sort: this.toSortRuleDto(query?.sort),
      limit: query?.limit,
      cursor: query?.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  // FIXME [maintainability] the 'type' of the updates are hardcoded as I couldn't find a way
  // to generate it with the API stub generator (ng-openapi-gen)
  private mapUpdatePayload(updatePayload: UpdatePayloadDto): UpdatePayload | undefined {
    if (updatePayload.type === 'assignment_created_payload') {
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
        requester: this.userMapper.toDomainSummary(dto.requester),
        status: this.requestStatusMapper.toDomain(dto.status),
        spaceId: dto.spaceId,
        spaceName: dto.spaceName,
      };
    } else if (updatePayload.type === 'student_joined_space_payload') {
      const dto = updatePayload as StudentJoinedSpaceUpdatePayloadDto;
      return {
        role: this.spaceRoleMapper.toDomain(dto.role),
        spaceMemberId: dto.spaceMemberId,
        spaceName: dto.spaceName,
        spaceId: dto.spaceId,
        student: this.userMapper.toDomainSummary(dto.student),
      };
    } else if (updatePayload.type === 'task_action_requested_payload') {
      const dto = updatePayload as TaskActionRequestedUpdatePayloadDto;
      return {
        requestId: dto.requestId,
        requester: this.userMapper.toDomainSummary(dto.requester),
        spaceName: dto.spaceName,
        taskTitle: dto.taskTitle,
      };
    } else if (updatePayload.type === 'team_action_requested_payload') {
      const dto = updatePayload as TeamActionRequestedUpdatePayloadDto;
      return {
        requestId: dto.requestId,
        requester: this.userMapper.toDomainSummary(dto.requester),
        spaceName: dto.spaceName,
      };
    } else if (updatePayload.type === 'team_status_changed_payload') {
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

  private toSortRuleDto(sortRules: UpdateSortRule[] | undefined): UpdateSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case UpdateSortField.CreatedAt:
              return UpdateSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
