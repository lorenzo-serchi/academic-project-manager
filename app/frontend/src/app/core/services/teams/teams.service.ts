/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { ListTeams$Params } from '../../api/generated/fn/teams/list-teams';
import { TeamsApi } from '../../api/generated/services';
import { TeamMapper } from '../../api/mappers/team/team.mapper';
import { ListTeamsQuery } from '../../../shared/model/team/list-teams-query';
import { Page } from '../../../shared/model/page';
import { TeamSummary } from '../../../shared/model/team/team-summary';
import { Team } from '../../../shared/model/team/team';

@Injectable({
  providedIn: 'root',
})
export class TeamsService {
  private readonly teamsApi = inject(TeamsApi);
  private readonly teamMapper = inject(TeamMapper);

  listTeams(query: ListTeamsQuery): Observable<Page<TeamSummary>> {
    const params: ListTeams$Params | undefined = this.teamMapper.toDto(query);
    return this.teamsApi.listTeams(params).pipe(
      map(teamsPageDto => {
        return this.teamMapper.toDomainPage(teamsPageDto);
      }),
    );
  }

  getTeam(id: string): Observable<Team> {
    return this.teamsApi
      .getTeam({ id: id })
      .pipe(map(teamDto => this.teamMapper.toDomain(teamDto)));
  }
}
