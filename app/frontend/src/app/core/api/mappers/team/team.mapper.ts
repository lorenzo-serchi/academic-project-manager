/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { TeamSummaryDto } from '../../generated/models/team-summary-dto';
import { UserMapper } from '../user/user.mapper';
import { TeamsPageDto } from '../../generated/models/teams-page-dto';
import { ListTeams$Params } from '../../generated/fn/teams/list-teams';
import { PaginationMapper } from '../pagination.mapper';
import { TeamSortRuleDto } from '../../generated/models/team-sort-rule-dto';
import { SortRuleMapper } from '../sort-rule.mapper';
import { TeamDto, TeamSortFieldDto } from '../../generated/models';
import { TeamMemberMapper } from './team-member.mapper';
import { Page } from '../../../../shared/model/page';
import { TeamSummary } from '../../../../shared/model/team/team-summary';
import { Team } from '../../../../shared/model/team/team';
import { ListTeamsQuery } from '../../../../shared/model/team/list-teams-query';
import { TeamSortField, TeamSortRule } from '../../../../shared/model/team/team-sort-rule';

@Injectable({
  providedIn: 'root',
})
export class TeamMapper {
  private readonly userMapper = inject(UserMapper);
  private readonly teamMemberMapper = inject(TeamMemberMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);

  toDomainPage(pageDto: TeamsPageDto): Page<TeamSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(teamSummaryDto => this.toDomainSummary(teamSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(teamDto: TeamDto): Team {
    return {
      id: teamDto.id,
      spaceId: teamDto.spaceId,
      createdAt: new Date(teamDto.createdAt),
      lastActiveAt: new Date(teamDto.lastActiveAt),
      discoverable: teamDto.discoverable,
      members: teamDto.members.map(teamMemberDto =>
        this.teamMemberMapper.toDomainSummary(teamMemberDto),
      ),
      membersCount: teamDto.membersCount,
      verified: teamDto.verified,
    };
  }

  toDomainSummary(teamSummaryDto: TeamSummaryDto): TeamSummary {
    return {
      id: teamSummaryDto.id,
      createdAt: new Date(teamSummaryDto.createdAt),
      lastActiveAt: new Date(teamSummaryDto.lastActiveAt),
      discoverable: teamSummaryDto.discoverable,
      leader: teamSummaryDto.leader
        ? this.userMapper.toDomainSummary(teamSummaryDto.leader)
        : undefined,
      membersCount: teamSummaryDto.membersCount,
      verified: teamSummaryDto.verified,
    };
  }

  toDto(query: ListTeamsQuery | undefined): ListTeams$Params | undefined {
    if (query === undefined) return undefined;
    return {
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      member: query.member,
      leader: query.leader,
      verified: query.verified,
      member_name_contains: query.member_name_contains,
      space_id_in: query.space_id_in,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: TeamSortRule[] | undefined): TeamSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case TeamSortField.LastActiveAt:
              return TeamSortFieldDto.LastActiveAt;
            case TeamSortField.CreatedAt:
              return TeamSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
