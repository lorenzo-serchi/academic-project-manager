/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { UserSummaryDto } from '../../generated/models/user-summary-dto';
import { ListUsers$Params } from '../../generated/fn/users/list-users';
import { UserRoleMapper } from './user-role.mapper';
import { SortRuleMapper } from '../sort-rule.mapper';
import { UserDto, UserSortFieldDto, UsersPageDto } from '../../generated/models';
import { PaginationMapper } from '../pagination.mapper';
import { UserSummary } from '../../../../shared/model/user/user-summary';
import { Page } from '../../../../shared/model/page';
import { User } from '../../../../shared/model/user/User';
import { UserSortField, UserSortRule } from '../../../../shared/model/user/user-sort-rule';
import { ListUsersQuery } from '../../../../shared/model/user/list-users-query';

@Injectable({
  providedIn: 'root',
})
export class UserMapper {
  private readonly userRoleMapper = inject(UserRoleMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);

  toDomainPage(pageDto: UsersPageDto): Page<UserSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(userSummaryDto => this.toDomainSummary(userSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(userDto: UserDto): User {
    return {
      id: userDto.id,
      firstName: userDto.firstName,
      lastName: userDto.lastName,
      fullName: userDto.firstName + ' ' + userDto.lastName,
      username: userDto.username,
      profilePictureUrl: userDto.profilePictureUrl,
      email: userDto.email,
      emailVerified: userDto.emailVerified,
      contactEmail: userDto.contactEmail,
      contactPhoneNumber: userDto.contactPhoneNumber,
      roles: userDto.roles.map(roleDto => this.userRoleMapper.toDomain(roleDto)),
      about: userDto.about,
      createdAt: new Date(userDto.createdAt),
    };
  }

  toDomainSummary(userSummaryDto: UserSummaryDto): UserSummary {
    return {
      id: userSummaryDto.id,
      firstName: userSummaryDto.firstName,
      lastName: userSummaryDto.lastName,
      fullName: userSummaryDto.firstName + ' ' + userSummaryDto.lastName,
      username: userSummaryDto.username,
      summary: userSummaryDto.summary,
      contactEmail: userSummaryDto.contactEmail,
      profilePictureUrl: userSummaryDto.profilePictureUrl,
    };
  }

  toDto(query: ListUsersQuery | undefined): ListUsers$Params | undefined {
    if (query === undefined) return undefined;
    return {
      ids: query.ids,
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      email_verified: query.email_verified,
      first_name: query.first_name,
      last_name: query.last_name,
      name_contains: query.name_contains,
      role: this.userRoleMapper.toDto(query.role),
      sort: this.toSortRuleDto(query.sort),
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: UserSortRule[] | undefined): string[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case UserSortField.LastName:
              return UserSortFieldDto.LastName;
            case UserSortField.CreatedAt:
              return UserSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
