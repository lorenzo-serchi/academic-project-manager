/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamsPageDto } from '../generated/models/teams-page-dto';
import { Page } from '../../types/page';
import { Team } from '../../types/domain/team/team';
import { TeamResponseDto } from '../generated/models/team-response-dto';
import { TeamUpdateCommand } from '../services/team/command/team-update-command';
import { TeamFetchOptions } from '../services/team/query/team-fetch-options';
import { UpdateTeam$Params } from '../generated/fn/teams/update-team';
import { TeamCreationCommand } from '../services/team/command/team-creation-command';
import { CreateTeam$Params } from '../generated/fn/teams/create-team';
import { TeamListQuery } from '../services/team/query/team-list-query';
import { ListTeams$Params } from '../generated/fn/teams/list-teams';
import { TeamFetchQuery } from '../services/team/query/team-fetch-query';
import { GetTeam$Params } from '../generated/functions';
import { TeamStatusDto } from '../generated/models/team-status-dto';
import { TeamStatus } from '../../types/domain/team/team-status';
import { TeamCapabilitiesDto } from '../generated/models/team-capabilities-dto';
import { TeamCapabilities } from '../../types/domain/team/team-capabilities';
import { TeamFetchOptionalField } from '../services/team/query/team-fetch-optional-field';
import { TeamFetchOptionalFieldDto } from '../generated/models/team-fetch-optional-field-dto';
import { TeamListOptionalField } from '../services/team/query/team-list-optional-field';
import { TeamListOptionalFieldDto } from '../generated/models/team-list-optional-field-dto';
import { TeamSortField, TeamSortRule } from '../services/team/query/team-sort-rule';
import { TeamSortRuleDto } from '../generated/models/team-sort-rule-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toDomainAssignment } from './assignment-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { TeamSortFieldDto } from '../generated/models';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainTeamMemberPage, toTeamMemberSortRulesDto } from './team-member-mapping';
import { toDomainUser } from './user-mapping';

export function toDomainTeamPage(pageDto: TeamsPageDto): Page<Team> {
  return toDomainPage(pageDto, teamDto => toDomainTeam({ team: teamDto }));
}

export function toDomainTeam({
  team: teamDto,
  capabilities: capabilitiesDto,
}: TeamResponseDto): Team {
  return {
    id: teamDto.id,
    leader: toDomainUser({ user: teamDto.leader }),
    membersCount: teamDto.membersCount,
    status: toDomainTeamStatus(teamDto.status),
    verified: teamDto.verifiedAt !== null,
    verifiedAt: teamDto.verifiedAt ? new Date(teamDto.verifiedAt) : null,
    discoverable: teamDto.discoverable,
    createdAt: new Date(teamDto.createdAt),
    lastActiveAt: new Date(teamDto.lastActiveAt),
    publishingConsent: teamDto.publishingConsent,
    spaceId: teamDto.spaceId,
    spaceName: teamDto.spaceName,
    members: teamDto.members !== undefined ? toDomainTeamMemberPage(teamDto.members) : undefined,
    assignment:
      teamDto.assignment !== undefined
        ? toDomainAssignment({ assignment: teamDto.assignment })
        : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainTeamCapabilities(capabilitiesDto) : undefined,
  };
}

function toDomainTeamStatus(teamStatusDto: TeamStatusDto): TeamStatus {
  switch (teamStatusDto) {
    case TeamStatusDto.Unverified:
      return TeamStatus.Unverified;
    case TeamStatusDto.Verified:
      return TeamStatus.Verified;
    case TeamStatusDto.Active:
      return TeamStatus.Active;
    case TeamStatusDto.Retired:
      return TeamStatus.Retired;
  }
}

export function toDomainTeamCapabilities(capabilitiesDto: TeamCapabilitiesDto): TeamCapabilities {
  return {
    canJoin: toDomainCapability(capabilitiesDto.canJoin),
    canLeave: toDomainCapability(capabilitiesDto.canLeave),
    canShow: toDomainCapability(capabilitiesDto.canShow),
    canHide: toDomainCapability(capabilitiesDto.canHide),
    canVerify: toDomainCapability(capabilitiesDto.canVerify),
    canRequestVerification: toDomainCapability(capabilitiesDto.canRequestVerification),
    canAssign: toDomainCapability(capabilitiesDto.canAssign),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
  };
}

export function toTeamUpdateDto(
  id: string,
  updateCmd: TeamUpdateCommand,
  fetchOptions?: TeamFetchOptions,
): UpdateTeam$Params {
  return {
    id: id,
    body: {
      discoverable: updateCmd.discoverable,
      status: updateCmd.status,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTeamCreationDto(
  creationCmd: TeamCreationCommand,
  fetchOptions?: TeamFetchOptions,
): CreateTeam$Params {
  return {
    body: {
      spaceId: creationCmd.spaceId,
      discoverable: creationCmd.discoverable,
      creatorPublishingConsent: creationCmd.creatorPublishingConsent,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toTeamFetchDto(fetchQuery: TeamFetchQuery): GetTeam$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toTeamListDto(listQuery?: TeamListQuery): ListTeams$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    space_id_in: listQuery.spaceIdIn,
    member_name_contains: listQuery.memberFullNameContains,
    created_after: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    member: listQuery.userIsMember,
    leader: listQuery.userIsLeader,
    verified: listQuery.verified,
    sort: toTeamSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    members_limit: listQuery.teamMembersLimit,
    sort_members: toTeamMemberSortRulesDto(listQuery.teamMembersSortRules),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toTeamSortRulesDto(sortRules?: TeamSortRule[]): TeamSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case TeamSortField.LastActiveAt:
            return TeamSortFieldDto.LastActiveAt;
          case TeamSortField.CreatedAt:
            return TeamSortFieldDto.CreatedAt;
          case TeamSortField.MembersCount:
            return TeamSortFieldDto.MembersCount;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}

function toFetchOptionsDto(
  fetchOptions?: TeamFetchOptions,
): Omit<GetTeam$Params, 'id'> | undefined {
  return {
    include: fetchOptions?.fieldsToInclude?.map(toFetchOptionalFieldDto),
    team_members_limit: fetchOptions?.teamMembersLimit,
    sort_team_members: toTeamMemberSortRulesDto(fetchOptions?.teamMembersSortRules),
  };
}

function toFetchOptionalFieldDto(optionalField: TeamFetchOptionalField): TeamFetchOptionalFieldDto {
  switch (optionalField) {
    case TeamFetchOptionalField.SpaceId:
      return TeamFetchOptionalFieldDto.SpaceId;
    case TeamFetchOptionalField.SpaceName:
      return TeamFetchOptionalFieldDto.SpaceName;
    case TeamFetchOptionalField.Members:
      return TeamFetchOptionalFieldDto.Members;
    case TeamFetchOptionalField.Assignment:
      return TeamFetchOptionalFieldDto.Assignment;
    case TeamFetchOptionalField.Capabilities:
      return TeamFetchOptionalFieldDto.Capabilities;
  }
}

function toListOptionalFieldDto(optionalField: TeamListOptionalField): TeamListOptionalFieldDto {
  switch (optionalField) {
    case TeamListOptionalField.SpaceId:
      return TeamListOptionalFieldDto.SpaceId;
    case TeamListOptionalField.SpaceName:
      return TeamListOptionalFieldDto.SpaceName;
    case TeamListOptionalField.Members:
      return TeamListOptionalFieldDto.Members;
    case TeamListOptionalField.Assignment:
      return TeamListOptionalFieldDto.Assignment;
  }
}
