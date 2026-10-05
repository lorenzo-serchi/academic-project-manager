/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMembersPageDto } from '../generated/models/space-members-page-dto';
import { Page } from '../../types/page';
import { SpaceMember } from '../../types/domain/space-member/space-member';
import { SpaceMemberResponseDto } from '../generated/models/space-member-response-dto';
import { SpaceMemberCreationCommand } from '../services/space-member/command/space-member-creation-command';
import { SpaceMemberFetchOptions } from '../services/space-member/query/space-member-fetch-options';
import { CreateSpaceMember$Params } from '../generated/fn/space-members/create-space-member';
import { SpaceMemberListQuery } from '../services/space-member/query/space-member-list-query';
import { ListSpaceMembers$Params } from '../generated/fn/space-members/list-space-members';
import {
  SpaceMemberSortField,
  SpaceMemberSortRule,
} from '../services/space-member/query/space-member-sort-rule';
import { SpaceMemberCapabilitiesDto } from '../generated/models/space-member-capabilities-dto';
import { SpaceMemberCapabilities } from '../../types/domain/space-member/space-member-capabiltiies';
import { GetSpaceMember$Params } from '../generated/functions';
import { SpaceMemberFetchOptionalField } from '../services/space-member/query/space-member-fetch-optional-field';
import { SpaceMemberFetchOptionalFieldDto } from '../generated/models/space-member-fetch-optional-field-dto';
import { SpaceMemberListOptionalField } from '../services/space-member/query/space-member-list-optional-field';
import { SpaceMemberListOptionalFieldDto } from '../generated/models/space-member-list-optional-field-dto';
import { SpaceMemberSortFieldDto } from '../generated/models/space-member-sort-field-dto';
import { SpaceRoleDto } from '../generated/models/space-role-dto';
import { SpaceRole } from '../../types/domain/space-member/space-role';
import { SpaceJoinRole } from '../services/space-member/command/space-join-role';
import { SpaceMemberCreationRoleDto } from '../generated/models/space-member-creation-role-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainUser } from './user-mapping';
import { SpaceMemberStatus } from '../../types/domain/space-member/space-member-status';
import { SpaceMemberStatusDto } from '../generated/models/space-member-status-dto';

export function toDomainSpaceMemberPage(pageDto: SpaceMembersPageDto): Page<SpaceMember> {
  return toDomainPage(pageDto, spaceMemberDto =>
    toDomainSpaceMember({ spaceMember: spaceMemberDto }),
  );
}

export function toDomainSpaceMember({
  spaceMember: spaceMemberDto,
  capabilities: capabilitiesDto,
}: SpaceMemberResponseDto): SpaceMember {
  return {
    id: spaceMemberDto.id,
    role: toDomainSpaceRole(spaceMemberDto.role),
    joinedAt: new Date(spaceMemberDto.joinedAt),
    status: toDomainSpaceMemberStatus(spaceMemberDto.status),
    leftAt: spaceMemberDto.leftAt !== null ? new Date(spaceMemberDto.leftAt) : null,
    activeAdvisoriesCount: spaceMemberDto.activeAdvisoriesCount,
    activeAdvisoriesLimit: spaceMemberDto.activeAdvisoriesLimit,
    user:
      spaceMemberDto.user !== undefined ? toDomainUser({ user: spaceMemberDto.user }) : undefined,
    spaceId: spaceMemberDto.spaceId,
    about: spaceMemberDto.about,
    capabilities:
      capabilitiesDto !== undefined ? toDomainSpaceMemberCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainSpaceRole(spaceRoleDto: SpaceRoleDto): SpaceRole {
  switch (spaceRoleDto) {
    case SpaceRoleDto.Advisor:
      return SpaceRole.Advisor;
    case SpaceRoleDto.Organizer:
      return SpaceRole.Organizer;
    case SpaceRoleDto.Candidate:
      return SpaceRole.Candidate;
  }
}

export function toDomainSpaceMemberCapabilities(
  capabilitiesDto: SpaceMemberCapabilitiesDto,
): SpaceMemberCapabilities {
  return {
    canChangeAbout: toDomainCapability(capabilitiesDto.canChangeAbout),
    canChangeActiveAdvisoriesLimit: toDomainCapability(
      capabilitiesDto.canChangeActiveAdvisoriesLimit,
    ),
    canAdvise: toDomainCapability(capabilitiesDto.canAdvise),
  };
}

export function toSpaceMemberCreationDto(
  creationCmd: SpaceMemberCreationCommand,
  fetchOptions?: SpaceMemberFetchOptions,
): CreateSpaceMember$Params {
  return {
    body: {
      activeAdvisoriesLimit: creationCmd.activeAdvisoriesLimit,
      password: creationCmd.password,
      role: toSpaceJoinRoleDto(creationCmd.role),
      spaceId: creationCmd.spaceId,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toSpaceMemberListDto(
  listQuery?: SpaceMemberListQuery,
): ListSpaceMembers$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    full_name_contains: listQuery.fullNameContains,
    space_role: toSpaceRoleDto(listQuery.spaceRole),
    space_id_in: listQuery.spaceIdIn,
    available_active_advisories_gte: listQuery.availableActiveAdvisoriesCountGte,
    joined_after: listQuery.joinedAfterOrAt?.toISOString(),
    joined_before: listQuery.joinedBefore?.toISOString(),
    has_left: listQuery.hasLeft,
    sort: toSpaceMemberSortRulesDto(listQuery.sort),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toSpaceMemberSortRulesDto(sortRules?: SpaceMemberSortRule[]): string[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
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

function toDomainSpaceMemberStatus(spaceMemberStatusDto: SpaceMemberStatusDto): SpaceMemberStatus {
  switch (spaceMemberStatusDto) {
    case SpaceMemberStatusDto.Active:
      return SpaceMemberStatus.Active;
    case SpaceMemberStatusDto.Inactive:
      return SpaceMemberStatus.Inactive;
    case SpaceMemberStatusDto.Left:
      return SpaceMemberStatus.Left;
  }
}

function toFetchOptionsDto(
  fetchOptions?: SpaceMemberFetchOptions,
): Omit<GetSpaceMember$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: SpaceMemberFetchOptionalField,
): SpaceMemberFetchOptionalFieldDto {
  switch (optionalField) {
    case SpaceMemberFetchOptionalField.SpaceId:
      return SpaceMemberFetchOptionalFieldDto.SpaceId;
    case SpaceMemberFetchOptionalField.About:
      return SpaceMemberFetchOptionalFieldDto.About;
    case SpaceMemberFetchOptionalField.Capabilities:
      return SpaceMemberFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(
  optionalField: SpaceMemberListOptionalField,
): SpaceMemberListOptionalFieldDto {
  switch (optionalField) {
    case SpaceMemberListOptionalField.User:
      return SpaceMemberListOptionalFieldDto.User;
    case SpaceMemberListOptionalField.SpaceId:
      return SpaceMemberListOptionalFieldDto.SpaceId;
    case SpaceMemberListOptionalField.About:
      return SpaceMemberListOptionalFieldDto.About;
  }
}

function toSpaceJoinRoleDto(joinSpaceRole: SpaceJoinRole): SpaceMemberCreationRoleDto {
  switch (joinSpaceRole) {
    case SpaceJoinRole.Advisor:
      return SpaceMemberCreationRoleDto.Advisor;
    case SpaceJoinRole.Candidate:
      return SpaceMemberCreationRoleDto.Candidate;
  }
}

function toSpaceRoleDto(spaceRole?: SpaceRole): SpaceRoleDto | undefined {
  switch (spaceRole) {
    case SpaceRole.Organizer:
      return SpaceRoleDto.Organizer;
    case SpaceRole.Advisor:
      return SpaceRoleDto.Advisor;
    case SpaceRole.Candidate:
      return SpaceRoleDto.Candidate;
    case undefined:
      return undefined;
  }
}
