/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, OnInit, Signal, signal } from '@angular/core';
import { TeamListQuery } from '../../../api/services/team/query/team-list-query';
import { TeamSortField } from '../../../api/services/team/query/team-sort-rule';
import { SortDirection } from '../../../types/sort-direction';
import { SearchBarComponent } from '../../../shared/components/util/search-bar/search-bar.component';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Card } from 'primeng/card';
import { UserCardComponent } from '../../../shared/components/util/user-card/user-card.component';
import { Tooltip } from 'primeng/tooltip';
import { Button } from 'primeng/button';
import { FloatLabel } from 'primeng/floatlabel';
import { Select, SelectChangeEvent } from 'primeng/select';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MaterialSymbol } from '../../../types/material-symbol';
import { Team } from '../../../types/domain/team/team';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { TeamService } from '../../../api/services/team/team.service';
import { TeamCreationDialogComponent } from './team-creation-dialog/team-creation-dialog.component';

@Component({
  selector: 'app-space-teams',
  imports: [
    SearchBarComponent,
    InfiniteScrollDirective,
    Card,
    UserCardComponent,
    Tooltip,
    Button,
    FloatLabel,
    Select,
    FormsModule,
    RouterLink,
    ReactiveFormsModule,
    TeamCreationDialogComponent,
  ],
  templateUrl: './space-teams.component.html',
  styleUrl: './space-teams.component.css',
})
export class SpaceTeamsComponent implements OnInit {
  protected readonly teams = signal<Team[]>([]);
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly teamCreationFormVisible = signal(false);
  protected readonly activeSortField = signal<TeamSortField>(TeamSortField.LastActiveAt);
  protected readonly availableSortingFields = Object.values(TeamSortField);
  private readonly teamService = inject(TeamService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly space = this.activeSpaceStore.space;
  // team creation
  protected readonly userCanCreateTeam = computed(
    () => this.space()?.capabilities?.canCreateTeam?.value,
  );
  // team list query
  private readonly teamListQuery: Signal<TeamListQuery>;
  private readonly memberFullNameContains = signal<string | undefined>(undefined);
  private readonly cursor = signal<string | undefined>(undefined);

  constructor() {
    this.activeSpaceStore.requireFields(['canCreateTeam_capability']);
    this.teamListQuery = computed(() => ({
      spaceIdIn: [this.space()?.id ?? ''],
      memberFullNameContains: this.memberFullNameContains(),
      sortRules: [
        {
          sortField: this.activeSortField(),
          sortDirection: (() => {
            switch (this.activeSortField()) {
              case TeamSortField.MembersCount:
              case TeamSortField.LastActiveAt:
              case TeamSortField.CreatedAt:
                return SortDirection.Desc;
            }
          })(),
        },
      ],
      cursor: this.cursor(),
    }));
  }

  ngOnInit(): void {
    this.loadTeams();
  }

  loadMoreTeams() {
    const query = this.teamListQuery();
    if (query.cursor) {
      this.teamService.listTeams(query).subscribe(teamsPage => {
        this.teams.update(currTeams => [...currTeams, ...(teamsPage.items ?? [])]);
        this.cursor.set(teamsPage.nextCursor);
      });
    }
  }

  protected applyTextSearchQuery(textSearchQuery: string): void {
    this.memberFullNameContains.set(textSearchQuery);
    this.loadTeams();
  }

  protected applySortCriteria(selectChangeEvent: SelectChangeEvent): void {
    this.activeSortField.set(selectChangeEvent.value as TeamSortField);
    this.loadTeams();
  }

  protected onTeamCreated(team: Team): void {
    this.teamCreationFormVisible.set(false);
    this.router.navigate([team.id], { relativeTo: this.route });
  }

  private loadTeams(): void {
    this.cursor.set(undefined);
    this.teamService.listTeams(this.teamListQuery()).subscribe(teamsPage => {
      this.teams.set(teamsPage.items);
      this.cursor.set(teamsPage.nextCursor);
    });
  }
}
