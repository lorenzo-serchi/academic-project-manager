/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamMembersPageDto } from '../generated/models/team-members-page-dto';
import { Page } from '../../types/page';
import { TeamMember } from '../../types/domain/team-member/team-member';
import { TeamMemberResponseDto } from '../generated/models/team-member-response-dto';
import {
  TeamMemberSortField,
  TeamMemberSortRule,
} from '../services/team-member/query/team-member-sort-rule';
import { TeamMemberCapabilitiesDto } from '../generated/models/team-member-capabilities-dto';
import { TeamMemberCapabilities } from '../../types/domain/team-member/team-member-capabilities';
import { TeamMemberSortFieldDto } from '../generated/models/team-member-sort-field-dto';
import { toDomainCapability } from './util/capability-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainPage } from './util/pagination-mapping';
import { toDomainUser } from './user-mapping';

export function toDomainTeamMemberPage(pageDto: TeamMembersPageDto): Page<TeamMember> {
  return toDomainPage(pageDto, teamMemberDto => toDomainTeamMember({ teamMember: teamMemberDto }));
}

export function toDomainTeamMember({
  teamMember: teamMemberDto,
  capabilities: capabilitiesDto,
}: TeamMemberResponseDto): TeamMember {
  return {
    id: teamMemberDto.id,
    user: toDomainUser({ user: teamMemberDto.user }),
    leader: teamMemberDto.leader,
    publishingConsent: teamMemberDto.publishingConsent,
    createdAt: new Date(teamMemberDto.createdAt),
    teamId: teamMemberDto.teamId,
    capabilities:
      capabilitiesDto !== undefined ? toDomainTeamMemberCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainTeamMemberCapabilities(
  capabilitiesDto: TeamMemberCapabilitiesDto,
): TeamMemberCapabilities {
  return {
    canGivePublishingConsent: toDomainCapability(capabilitiesDto.canGivePublishingConsent),
    canWithholdPublishingConsent: toDomainCapability(capabilitiesDto.canWithholdPublishingConsent),
  };
}

export function toTeamMemberSortRulesDto(sortRules?: TeamMemberSortRule[]): string[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
      (() => {
        switch (sortRule.sortField) {
          case TeamMemberSortField.JoinedAt:
            return TeamMemberSortFieldDto.JoinedAt;
        }
      })(),
      sortRule.sortDirection,
    ),
  );
}
