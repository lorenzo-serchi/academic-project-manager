/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, input, OnInit, output, Signal, signal } from '@angular/core';
import { CardModule } from 'primeng/card';
import { ScrollerModule } from 'primeng/scroller';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { MultiSelectModule } from 'primeng/multiselect';
import { SliderModule } from 'primeng/slider';
import { TagModule } from 'primeng/tag';
import { ProgressBarModule } from 'primeng/progressbar';
import { FormsModule } from '@angular/forms';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { UserCardComponent } from '../../../../shared/components/util/user-card/user-card.component';
import { DompurifyPipe } from '../../../../shared/pipes/dompurify.pipe';
import { FloatLabel } from 'primeng/floatlabel';
import { SearchBarComponent } from '../../../../shared/components/util/search-bar/search-bar.component';
import { Select, SelectChangeEvent } from 'primeng/select';
import { SpaceListQuery } from '../../../../api/services/space/query/space-list-query';
import {
  SpaceSortField,
  SpaceSortRule,
} from '../../../../api/services/space/query/space-sort-rule';
import { SortDirection } from '../../../../types/sort-direction';
import { Space } from '../../../../types/domain/space/space';
import { SpaceService } from '../../../../api/services/space/space.service';
import { Spaces } from '../../../../types/domain/space/spaces';
import { ScrollTopComponent } from '../../../../shared/components/util/scroll-top/scroll-top.component';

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
    UserCardComponent,
    DompurifyPipe,
    FloatLabel,
    SearchBarComponent,
    Select,
    ScrollTopComponent,
  ],
  templateUrl: './space-list.component.html',
  styleUrl: './space-list.component.css',
})
export class SpaceListComponent implements OnInit {
  public readonly selectedSpace = input<Space | undefined>(undefined);
  public readonly selectedSpaceChange = output<Space | undefined>();
  public readonly splitView = input<boolean>(true);
  protected readonly spaces = signal<Space[]>([]);
  // sorting
  protected readonly sortingOptions = Object.values(SpaceSortField);
  protected readonly selectedSortingOption = signal<SpaceSortRule>({
    sortField: SpaceSortField.CreatedAt,
    sortDirection: SortDirection.Desc,
  });
  private readonly spaceService = inject(SpaceService);
  // query
  private readonly spaceListQuery: Signal<SpaceListQuery>;
  private readonly cursor = signal<string | undefined>(undefined);
  // text search
  private readonly textSearchQuery = signal<string | undefined>(undefined);
  // description
  private readonly splitViewDescriptionHeadlineMinWords = 1;
  private readonly splitViewDescriptionHeadlineMaxWords = 20;
  private readonly splitViewDescriptionHeadlineMaxFragments = 1;
  private readonly splitViewDescriptionSummaryCutoff = 250;
  private readonly fullViewDescriptionHeadlineMinWords = 1;
  private readonly fullViewDescriptionHeadlineMaxWords = 40;
  private readonly fullViewDescriptionHeadlineMaxFragments = 5;
  private readonly fullViewDescriptionSummaryCutoff = 500;
  private readonly descriptionHeadlineMinWords = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewDescriptionHeadlineMinWords
      : this.fullViewDescriptionHeadlineMinWords,
  );
  private readonly descriptionHeadlineMaxWords = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewDescriptionHeadlineMaxWords
      : this.fullViewDescriptionHeadlineMaxWords,
  );
  private readonly descriptionHeadlineMaxFragments = computed(() =>
    this.splitView() && this.textSearchQuery()
      ? this.splitViewDescriptionHeadlineMaxFragments
      : this.fullViewDescriptionHeadlineMaxFragments,
  );
  private readonly descriptionSummaryCutoff = computed(() =>
    this.splitView()
      ? this.splitViewDescriptionSummaryCutoff
      : this.fullViewDescriptionSummaryCutoff,
  );

  constructor() {
    this.spaceListQuery = computed(() => ({
      textSearchQuery: this.textSearchQuery(),
      userIsMember: false,
      descriptionSummaryCutoff: this.descriptionSummaryCutoff(),
      descriptionHeadlineOptions: {
        headlineMinWords: this.descriptionHeadlineMinWords(),
        headlineMaxWords: this.descriptionHeadlineMaxWords(),
        headlineMaxFragments: this.descriptionHeadlineMaxFragments(),
      },
      fieldsToInclude: ['organizer'],
      sortRules: [this.selectedSortingOption()],
      limit: 20,
      cursor: this.cursor(),
    }));
  }

  ngOnInit(): void {
    this.loadSpaces();
  }

  protected toggleSelection(space: Space) {
    if (this.selectedSpace()?.id === space.id) {
      this.selectedSpaceChange.emit(undefined);
    } else {
      this.selectedSpaceChange.emit(space);
    }
  }

  protected applyTextSearchQuery(textSearchQuery: string) {
    this.textSearchQuery.set(textSearchQuery);
    this.loadSpaces();
  }

  protected applySortCriteria(selectChangeEvent: SelectChangeEvent) {
    const sortField = selectChangeEvent.value as SpaceSortField;
    if (sortField !== undefined) {
      const sortDirection = (() => {
        switch (sortField) {
          case SpaceSortField.Name:
            return SortDirection.Asc;
          case SpaceSortField.CreatedAt:
            return SortDirection.Desc;
          case SpaceSortField.MembersCount:
            return SortDirection.Desc;
        }
      })();
      this.selectedSortingOption.set({
        sortField: sortField,
        sortDirection: sortDirection,
      });
      this.loadSpaces();
    }
  }

  protected loadMoreSpaces() {
    const spaceListQuery = this.spaceListQuery();
    if (spaceListQuery.cursor) {
      this.spaceService.listSpaces(spaceListQuery).subscribe({
        next: (spaces: Spaces) => {
          this.spaces.update(currSpaces => {
            currSpaces.push(...(spaces.page.items ?? []));
            return currSpaces;
          });
          this.cursor.set(spaces.page.nextCursor);
        },
      });
    }
  }

  private loadSpaces() {
    this.cursor.set(undefined);
    this.spaceService.listSpaces(this.spaceListQuery()).subscribe(spaces => {
      this.spaces.set(spaces.page.items ?? []);
      this.cursor.set(spaces.page.nextCursor);
    });
  }
}
