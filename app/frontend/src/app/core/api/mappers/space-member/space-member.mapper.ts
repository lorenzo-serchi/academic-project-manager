/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { ListSpaceMembers$Params } from '../../generated/fn/space-members/list-space-members';
import { SpaceRoleMapper } from './space-role.mapper';

import { PaginationMapper } from '../pagination.mapper';
import {
  SpaceMemberDto,
  SpaceMemberSortFieldDto,
  SpaceMembersPageDto,
  SpaceMemberSummaryDto,
} from '../../generated/models';
import { SortRuleMapper } from '../sort-rule.mapper';
import { UserMapper } from '../user/user.mapper';
import { CreateSpaceMember$Params } from '../../generated/fn/space-members/create-space-member';
import { Page } from '../../../../shared/model/page';
import { SpaceMember } from '../../../../shared/model/space-member/space-member';
import { JoinSpaceRequest } from '../../../../shared/model/space-member/join-space-request';
import { ListSpaceMembersQuery } from '../../../../shared/model/space-member/list-space-members-query';
import { SpaceMemberSummary } from '../../../../shared/model/space-member/space-member-summary';
import {
  SpaceMemberSortField,
  SpaceMemberSortRule,
} from '../../../../shared/model/space-member/space-member-sort-rule';

@Injectable({
  providedIn: 'root',
})
export class SpaceMemberMapper {
  private readonly spaceRoleMapper = inject(SpaceRoleMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly userMapper = inject(UserMapper);

  toDomainPage(pageDto: SpaceMembersPageDto): Page<SpaceMember> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(spaceMemberDto => this.toDomain(spaceMemberDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(spaceMemberDto: SpaceMemberDto): SpaceMember {
    return {
      id: spaceMemberDto.id,
      spaceId: spaceMemberDto.spaceId,
      role: this.spaceRoleMapper.toDomain(spaceMemberDto.role),
      activelyAdvisedTasksCount: spaceMemberDto.activelyAdvisedTasksCount,
      joinedAt: new Date(spaceMemberDto.joinedAt),
      maxAdvisableTasks: spaceMemberDto.maxAdvisableTasks,
      user: this.userMapper.toDomainSummary(spaceMemberDto.user),
    };
  }

  toCreationDto(request: JoinSpaceRequest): CreateSpaceMember$Params {
    return {
      body: {
        maxAdvisableTasks: request.maxAdvisableTasks,
        password: request.password,
        role: this.spaceRoleMapper.toJoinSpaceRoleDto(request.role),
        spaceId: request.spaceId,
      },
    };
  }

  toListQueryDto(query: ListSpaceMembersQuery | undefined): ListSpaceMembers$Params | undefined {
    if (query === undefined) return undefined;
    return {
      available_advisable_tasks: query.available_advisable_tasks,
      full_name_contains: query.full_name_contains,
      joined_after: query.joined_after?.toISOString(),
      joined_before: query.joined_before?.toISOString(),
      space_id_in: query.space_id_in,
      space_role: this.spaceRoleMapper.toDto(query.space_role),
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toDomainSummary(spaceMemberSummaryDto: SpaceMemberSummaryDto): SpaceMemberSummary {
    return {
      id: spaceMemberSummaryDto.id,
      role: this.spaceRoleMapper.toDomain(spaceMemberSummaryDto.role),
      user:
        spaceMemberSummaryDto.user === undefined
          ? undefined
          : this.userMapper.toDomainSummary(spaceMemberSummaryDto.user),
    };
  }

  private toSortRuleDto(sortRules: SpaceMemberSortRule[] | undefined): string[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case SpaceMemberSortField.LastName:
              return SpaceMemberSortFieldDto.LastName;
            case SpaceMemberSortField.JoinedAt:
              return SpaceMemberSortFieldDto.JoinedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
