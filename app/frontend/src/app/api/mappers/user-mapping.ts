/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UsersPageDto } from '../generated/models/users-page-dto';
import { Page } from '../../types/page';
import { User } from '../../types/domain/user/user';
import { UserResponseDto } from '../generated/models/user-response-dto';
import { UserFetchQuery } from '../services/user/query/user-fetch-query';
import { GetUser$Params } from '../generated/functions';
import { UserListQuery } from '../services/user/query/user-list-query';
import { ListUsers$Params } from '../generated/fn/users/list-users';
import { UserCapabilitiesDto } from '../generated/models/user-capabilities-dto';
import { UserCapabilities } from '../../types/domain/user/user-capabilities';
import { UserFetchOptions } from '../services/user/query/user-fetch-options';
import { UserFetchOptionalField } from '../services/user/query/user-fetch-optional-field';
import { UserFetchOptionalFieldDto } from '../generated/models/user-fetch-optional-field-dto';
import { UserListOptionalField } from '../services/user/query/user-list-optional-field';
import { UserListOptionalFieldDto } from '../generated/models/user-list-optional-field-dto';
import { UserSortField, UserSortRule } from '../services/user/query/user-sort-rule';
import { UserSortFieldDto } from '../generated/models/user-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { UserRoleDto } from '../generated/models/user-role-dto';
import { UserRole } from '../../types/domain/user/user-role';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';

export function toDomainUserPage(pageDto: UsersPageDto): Page<User> {
  return toDomainPage(pageDto, userDto => toDomainUser({ user: userDto }));
}

export function toDomainUser({
  user: userDto,
  capabilities: capabilitiesDto,
}: UserResponseDto): User {
  return {
    id: userDto.id,
    firstName: userDto.firstName,
    lastName: userDto.lastName,
    fullName: userDto.firstName + ' ' + userDto.lastName,
    username: userDto.username,
    createdAt: new Date(userDto.createdAt),
    roles: userDto.roles?.map(toDomainUserRole),
    email: userDto.email,
    emailVerified: userDto.emailVerified,
    contactEmail: userDto.contactEmail,
    contactPhoneNumber: userDto.contactPhoneNumber,
    about: userDto.about,
    summary: userDto.summary,
    profilePictureUrl: userDto.profilePictureUrl,
    capabilities:
      capabilitiesDto !== undefined ? toDomainUserCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainUserCapabilities(capabilitiesDto: UserCapabilitiesDto): UserCapabilities {
  return {
    canChangeSummary: toDomainCapability(capabilitiesDto.canChangeSummary),
    canChangeAbout: toDomainCapability(capabilitiesDto.canChangeAbout),
    canChangeProfilePicture: toDomainCapability(capabilitiesDto.canChangeProfilePicture),
    canChangeContactEmail: toDomainCapability(capabilitiesDto.canChangeContactEmail),
    canChangeContactPhoneNumber: toDomainCapability(capabilitiesDto.canChangeContactPhoneNumber),
  };
}

export function toUserFetchDto(fetchQuery: UserFetchQuery): GetUser$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toUserListDto(listQuery?: UserListQuery): ListUsers$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    id_in: listQuery.idIn,
    full_name_contains: listQuery.fullNameContains,
    first_name: listQuery.firstName,
    last_name: listQuery.lastName,
    email_verified: listQuery.emailVerified,
    created_after: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    role: toUserRoleDto(listQuery.role),
    sort: toUserSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toUserSortRulesDto(sortRules?: UserSortRule[]): string[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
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

function toFetchOptionsDto(
  fetchOptions?: UserFetchOptions,
): Omit<GetUser$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(optionalField: UserFetchOptionalField): UserFetchOptionalFieldDto {
  switch (optionalField) {
    case UserFetchOptionalField.Roles:
      return UserFetchOptionalFieldDto.Roles;
    case UserFetchOptionalField.Email:
      return UserFetchOptionalFieldDto.Email;
    case UserFetchOptionalField.EmailVerified:
      return UserFetchOptionalFieldDto.EmailVerified;
    case UserFetchOptionalField.ContactEmail:
      return UserFetchOptionalFieldDto.ContactEmail;
    case UserFetchOptionalField.ContactPhone:
      return UserFetchOptionalFieldDto.ContactPhone;
    case UserFetchOptionalField.About:
      return UserFetchOptionalFieldDto.About;
    case UserFetchOptionalField.Summary:
      return UserFetchOptionalFieldDto.Summary;
    case UserFetchOptionalField.ProfilePictureUrl:
      return UserFetchOptionalFieldDto.ProfilePictureUrl;
    case UserFetchOptionalField.Capabilities:
      return UserFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(optionalField: UserListOptionalField): UserListOptionalFieldDto {
  switch (optionalField) {
    case UserListOptionalField.Roles:
      return UserListOptionalFieldDto.Roles;
    case UserListOptionalField.Email:
      return UserListOptionalFieldDto.Email;
    case UserListOptionalField.EmailVerified:
      return UserListOptionalFieldDto.EmailVerified;
    case UserListOptionalField.ContactEmail:
      return UserListOptionalFieldDto.ContactEmail;
    case UserListOptionalField.ContactPhone:
      return UserListOptionalFieldDto.ContactPhone;
    case UserListOptionalField.About:
      return UserListOptionalFieldDto.About;
    case UserListOptionalField.Summary:
      return UserListOptionalFieldDto.Summary;
    case UserListOptionalField.ProfilePictureUrl:
      return UserListOptionalFieldDto.ProfilePictureUrl;
  }
}

function toDomainUserRole(userRoleDto: UserRoleDto): UserRole {
  switch (userRoleDto) {
    case UserRoleDto.Admin:
      return UserRole.Admin;
    case UserRoleDto.Professor:
      return UserRole.Professor;
    case UserRoleDto.Student:
      return UserRole.Student;
  }
}

function toUserRoleDto(userRole?: UserRole): UserRoleDto | undefined {
  if (userRole === undefined) return undefined;
  switch (userRole) {
    case UserRole.Admin:
      return UserRoleDto.Admin;
    case UserRole.Professor:
      return UserRoleDto.Professor;
    case UserRole.Student:
      return UserRoleDto.Student;
  }
}
