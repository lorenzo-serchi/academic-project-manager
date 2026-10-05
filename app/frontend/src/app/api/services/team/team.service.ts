/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { listTeams, ListTeams$Params } from '../../generated/fn/teams/list-teams';
import { TeamListQuery } from './query/team-list-query';
import { Page } from '../../../types/page';
import { TeamCreationCommand } from './command/team-creation-command';
import { createTeam, CreateTeam$Params } from '../../generated/fn/teams/create-team';
import { updateTeam, UpdateTeam$Params } from '../../generated/fn/teams/update-team';
import { TeamUpdateCommand } from './command/team-update-command';
import { TeamFetchOptions } from './query/team-fetch-options';
import { TeamFetchQuery } from './query/team-fetch-query';
import { getTeam, GetTeam$Params } from '../../generated/functions';
import { Team } from '../../../types/domain/team/team';
import { Api } from '../../generated/api';
import {
  toDomainTeam,
  toDomainTeamPage,
  toTeamCreationDto,
  toTeamFetchDto,
  toTeamListDto,
  toTeamUpdateDto,
} from '../../mappers/team-mapping';

@Injectable({
  providedIn: 'root',
})
export class TeamService {
  private readonly api = inject(Api);

  createTeam(creationCmd: TeamCreationCommand, fetchOptions?: TeamFetchOptions): Observable<Team> {
    const params: CreateTeam$Params = toTeamCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createTeam, params).pipe(map(toDomainTeam));
  }

  updateTeam(
    id: string,
    updateCmd: TeamUpdateCommand,
    fetchOptions?: TeamFetchOptions,
  ): Observable<Team> {
    const params: UpdateTeam$Params = toTeamUpdateDto(id, updateCmd, fetchOptions);
    return this.api.invoke(updateTeam, params).pipe(map(toDomainTeam));
  }

  listTeams(listQuery: TeamListQuery): Observable<Page<Team>> {
    const params: ListTeams$Params | undefined = toTeamListDto(listQuery);
    return this.api.invoke(listTeams, params).pipe(map(toDomainTeamPage));
  }

  getTeam(fetchQuery: TeamFetchQuery): Observable<Team> {
    const params: GetTeam$Params = toTeamFetchDto(fetchQuery);
    return this.api.invoke(getTeam, params).pipe(map(toDomainTeam));
  }
}
