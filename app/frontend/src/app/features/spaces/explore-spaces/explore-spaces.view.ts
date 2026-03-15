/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit, signal } from '@angular/core';
import { SplitterModule } from 'primeng/splitter';

import { SpaceDetailComponent } from './detail/space-detail.component';
import { SpaceListComponent } from './list/space-list.component';
import { SpacesService } from '../../../core/services/spaces/spaces.service';
import { Page } from '../../../shared/model/page';
import { Space } from '../../../shared/model/space/space';
import { ListSpacesQuery } from '../../../shared/model/space/list-spaces-query';
import { SpaceSummary } from '../../../shared/model/space/space-summary';
import { SpaceSearchComponent } from './search/space-search.component';
import { SpaceSortField } from '../../../shared/model/space/space-sort-rule';
import { SortDirection } from '../../../shared/model/sort-direction';

@Component({
  selector: 'app-explore-spaces',
  imports: [SpaceDetailComponent, SplitterModule, SpaceListComponent, SpaceSearchComponent],
  templateUrl: './explore-spaces.view.html',
  styleUrl: './explore-spaces.view.css',
})
export class ExploreSpacesView implements OnInit {
  spaces = signal<SpaceSummary[]>([]);
  selectedSpace: Space | undefined;
  private readonly spacesLimit = 10;
  private readonly spacesService = inject(SpacesService);
  private readonly query: ListSpacesQuery = {
    sort: [
      {
        sortField: SpaceSortField.CreatedAt,
        sortDirection: SortDirection.Desc,
      },
    ],
  };

  ngOnInit(): void {
    this.loadSpaces();
  }

  onSelectionChange(spaceSummary: SpaceSummary) {
    this.spacesService.getSpace(spaceSummary.id).subscribe((space: Space) => {
      this.selectedSpace = space;
    });
  }

  applyQuery(query: string) {
    this.query.cursor = undefined;
    this.query.text_search_query = query;
    this.spaces.set([]);
    this._loadSpaces(this.query);
  }

  loadSpaces() {
    this._loadSpaces(this.query);
  }

  loadMoreSpaces() {
    if (this.query.cursor) {
      this._loadSpaces(this.query);
    }
  }

  private _loadSpaces(query: ListSpacesQuery) {
    query.member = false;
    query.limit = this.spacesLimit;
    this.spacesService.listSpaces(query).subscribe({
      next: (page: Page<SpaceSummary>) => {
        this.spaces.update(spaces => {
          spaces.push(...(page.data ?? []));
          return spaces;
        });
        this.query.cursor = page.nextCursor;
      },
    });
  }
}
