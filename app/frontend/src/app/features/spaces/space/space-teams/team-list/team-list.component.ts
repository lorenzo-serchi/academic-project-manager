/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, output } from '@angular/core';
import { DatePipe } from '@angular/common';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { UserCardComponent } from '../../../../../shared/components/user-card/user-card.component';
import { PrimeNgTableAdapterService } from '../../../../../core/mappers/prime-ng-table-adapter.service';
import { Checkbox } from 'primeng/checkbox';
import { FormsModule } from '@angular/forms';
import { ListTeamsQuery } from '../../../../../shared/model/team/list-teams-query';
import { SortDirection } from '../../../../../shared/model/sort-direction';
import {
  TeamSortField,
  TeamSortRule,
  toTeamSortField,
} from '../../../../../shared/model/team/team-sort-rule';
import { TeamSummary } from '../../../../../shared/model/team/team-summary';

@Component({
  selector: 'app-team-list',
  imports: [
    DatePipe,
    InfiniteScrollDirective,
    TableModule,
    UserCardComponent,
    Checkbox,
    FormsModule,
  ],
  templateUrl: './team-list.component.html',
  styleUrl: './team-list.component.css',
})
export class TeamListComponent {
  teams = input.required<TeamSummary[]>();
  selectedTeam = output<TeamSummary | undefined>();
  loadTeamsRequested = output<ListTeamsQuery>();
  loadMoreTeamsRequested = output<ListTeamsQuery>();
  protected readonly teamSortField = TeamSortField;
  private readonly primengAdapter = inject(PrimeNgTableAdapterService);
  private readonly sortRules: TeamSortRule[] = [
    {
      sortField: TeamSortField.CreatedAt,
      sortDirection: SortDirection.Desc,
    },
  ];
  private readonly query: ListTeamsQuery = {
    sort: this.sortRules,
  };

  onSelectionChange(team: TeamSummary) {
    this.selectedTeam.emit(team);
  }

  rowTrackBy(index: number, item: TeamSummary) {
    return item.id;
  }

  loadTeams(event: TableLazyLoadEvent) {
    if (event.sortField === undefined) {
      this.query.sort = this.sortRules;
    } else {
      this.query.sort = this.primengAdapter.toSortRule(
        event.sortField ?? TeamSortField.CreatedAt,
        event?.sortOrder ?? -1,
        (field, sortDirection) => {
          return {
            sortField: toTeamSortField(field),
            sortDirection: sortDirection,
          };
        },
      );
    }
    this.loadTeamsRequested.emit(this.query);
  }

  loadMoreTeams() {
    this.loadMoreTeamsRequested.emit(this.query);
  }

  protected readonly TeamSortField = TeamSortField;
}
