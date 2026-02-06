/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, output } from '@angular/core';
import { CardModule } from 'primeng/card';
import { ScrollerModule } from 'primeng/scroller';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { MultiSelectModule } from 'primeng/multiselect';
import { SliderModule } from 'primeng/slider';
import { TagModule } from 'primeng/tag';
import { ProgressBarModule } from 'primeng/progressbar';
import { FormsModule } from '@angular/forms';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { UserAvatarComponent } from '../../../../shared/components/user-avatar/user-avatar.component';

import { PrimeNgTableAdapterService } from '../../../../core/mappers/prime-ng-table-adapter.service';
import { UserCardComponent } from '../../../../shared/components/user-card/user-card.component';
import { Space } from '../../../../shared/model/space/space';
import { UserSummary } from '../../../../shared/model/user/user-summary';
import { ListSpacesQuery } from '../../../../shared/model/space/list-spaces-query';
import {
  SpaceSortField,
  SpaceSortRule,
  toSpaceSortField,
} from '../../../../shared/model/space/space-sort-rule';
import { SortDirection } from '../../../../shared/model/sort-direction';

@Component({
  selector: 'app-space-list',
  imports: [
    CardModule,
    ScrollerModule,
    TableModule,
    ButtonModule,
    IconFieldModule,
    InputIconModule,
    MultiSelectModule,
    SliderModule,
    TagModule,
    ProgressBarModule,
    FormsModule,
    InfiniteScrollDirective,
    UserAvatarComponent,
    UserCardComponent,
  ],
  templateUrl: './space-list.component.html',
  styleUrl: './space-list.component.css',
})
export class SpaceListComponent {
  spaces = input.required<Space[]>();
  professors = input<UserSummary[]>([]);
  spaceSelected = output<Space>();
  loadSpacesRequested = output<ListSpacesQuery>();
  loadMoreSpacesRequested = output<ListSpacesQuery>();
  loadMoreProfessorsRequested = output<void>();
  private readonly primengAdapter = inject(PrimeNgTableAdapterService);
  private readonly defaultSortRules: SpaceSortRule[] = [
    {
      sortField: SpaceSortField.CreatedAt,
      sortDirection: SortDirection.Desc,
    },
  ];
  private readonly query: ListSpacesQuery = {
    sort: this.defaultSortRules,
  };

  onSelectionChange(space: Space) {
    this.spaceSelected.emit(space);
  }

  rowTrackBy(index: number, item: Space) {
    return item.id;
  }

  filterByOrganizers(professorIds: string[]) {
    this.query.organizer_id_in = professorIds.length === 0 ? undefined : professorIds;
    this.loadSpacesRequested.emit(this.query);
  }

  loadMoreProfessors() {
    this.loadMoreProfessorsRequested.emit();
  }

  loadSpaces(event: TableLazyLoadEvent) {
    if (event.sortField === undefined) {
      this.query.sort = this.defaultSortRules;
    } else {
      this.query.sort = this.primengAdapter.toSortRule(
        event.sortField ?? SpaceSortField.CreatedAt,
        event?.sortOrder ?? -1,
        (field, sortDirection) => {
          return {
            sortField: toSpaceSortField(field),
            sortDirection: sortDirection,
          };
        },
      );
    }
    this.loadSpacesRequested.emit(this.query);
  }

  loadMoreSpaces() {
    this.loadMoreSpacesRequested.emit(this.query);
  }

  protected readonly SpaceSortField = SpaceSortField;
}
