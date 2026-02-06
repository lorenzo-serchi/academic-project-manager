/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { Splitter } from 'primeng/splitter';
import { TeamsService } from '../../../../core/services/teams/teams.service';
import { ActivatedRoute } from '@angular/router';
import { TeamListComponent } from './team-list/team-list.component';
import { TeamSearchComponent } from './team-search/team-search.component';
import { TeamDetailComponent } from './team-detail/team-detail.component';
import { TeamSummary } from '../../../../shared/model/team/team-summary';
import { Team } from '../../../../shared/model/team/team';
import { ListTeamsQuery } from '../../../../shared/model/team/list-teams-query';
import { Page } from '../../../../shared/model/page';

@Component({
  selector: 'app-space-teams',
  imports: [Splitter, TeamListComponent, TeamSearchComponent, TeamDetailComponent],
  templateUrl: './space-teams.view.html',
  styleUrl: './space-teams.view.css',
})
export class SpaceTeamsView implements OnInit {
  spaceId = '';
  // FIXME: [ux] this causes a page flash
  teams: TeamSummary[] = [];
  selectedTeam: Team | undefined;
  private teamsCursor: string | undefined;
  private readonly teamsService = inject(TeamsService);
  private readonly route = inject(ActivatedRoute);
  private readonly teamsLimit = 30;

  ngOnInit() {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) throw new Error('Space id not found');
  }

  onSelectionChange(teamSummary: TeamSummary | undefined) {
    if (teamSummary) {
      this.teamsService.getTeam(teamSummary.id).subscribe({
        next: team => {
          this.selectedTeam = team;
        },
      });
    } else {
      this.selectedTeam = undefined;
    }
  }

  loadTeams(query: ListTeamsQuery) {
    this.teams = [];
    this.teamsCursor = undefined;
    this._loadTeams(query);
  }

  loadMoreTeams(query: ListTeamsQuery) {
    if (this.teamsCursor) {
      query.cursor = this.teamsCursor;
      this._loadTeams(query);
    }
  }

  private _loadTeams(query: ListTeamsQuery) {
    query.space_id_in = [this.spaceId];
    query.limit = this.teamsLimit;
    this.teamsService.listTeams(query).subscribe({
      next: (page: Page<TeamSummary>) => {
        this.teams.push(...(page.data ?? []));
        this.teamsCursor = page.nextCursor;
      },
    });
  }
}
