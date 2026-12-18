/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Card } from 'primeng/card';
import { Component, computed, inject, OnInit, Signal, signal } from '@angular/core';
import { Button, ButtonDirective } from 'primeng/button';
import { RouterLink } from '@angular/router';
import { RoleService } from '../../../core/services/auth/roles/role.service';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { SpaceListQuery } from '../../../api/services/space/query/space-list-query';
import { SpaceSortField, SpaceSortRule } from '../../../api/services/space/query/space-sort-rule';
import { SortDirection } from '../../../types/sort-direction';
import { Tooltip } from 'primeng/tooltip';
import { SearchBarComponent } from '../../../shared/components/util/search-bar/search-bar.component';
import { DompurifyPipe } from '../../../shared/pipes/dompurify.pipe';
import { Select, SelectChangeEvent } from 'primeng/select';
import { FloatLabel } from 'primeng/floatlabel';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { MaterialSymbol } from '../../../types/material-symbol';
import { LayoutService } from '../../../core/services/layout/layout.service';
import { NgClass } from '@angular/common';
import { ChipComponent } from '../../../shared/components/util/chip/chip.component';
import { RelativeTimePipe } from '../../../shared/pipes/relative-time.pipe';
import { UserCardComponent } from '../../../shared/components/util/user-card/user-card.component';
import { SpaceService } from '../../../api/services/space/space.service';
import { Space } from '../../../types/domain/space/space';
import { SpaceListOptionalField } from '../../../api/services/space/query/space-optional-field';
import { SpaceCreationDialogComponent } from './space-creation-dialog/space-creation-dialog.component';

interface State {
  gridViewActive: boolean;
  selectedSortingOption: SpaceSortRule;
}

@Component({
  selector: 'app-joined-spaces',
  imports: [
    Card,
    Button,
    RouterLink,
    ReactiveFormsModule,
    Tooltip,
    SearchBarComponent,
    DompurifyPipe,
    Select,
    FormsModule,
    FloatLabel,
    InfiniteScrollDirective,
    ButtonDirective,
    NgClass,
    ChipComponent,
    RelativeTimePipe,
    UserCardComponent,
    SpaceCreationDialogComponent,
  ],
  templateUrl: './joined-spaces.component.html',
  styleUrl: './joined-spaces.component.css',
})
export class JoinedSpacesComponent implements OnInit {
  protected readonly screen = inject(LayoutService);
  protected readonly role = inject(RoleService);
  protected readonly MaterialSymbol = MaterialSymbol;
  // space creation
  protected userCanCreateSpace = signal<boolean>(false);
  protected spaceCreationFormVisible = false;
  // space listing
  protected readonly spaces = signal<Space[]>([]);
  protected readonly displayOrganizer = computed(() => !this.role.isProfessor());
  protected readonly sortingOptions = Object.values(SpaceSortField);
  private readonly spaceService = inject(SpaceService);
  // local state
  private readonly defaultState: State = {
    gridViewActive: true,
    selectedSortingOption: {
      sortField: SpaceSortField.CreatedAt,
      sortDirection: SortDirection.Desc,
    },
  };
  private readonly state = signal<State>(this.defaultState);
  protected readonly gridViewActive = computed(() => this.state().gridViewActive);
  protected readonly selectedSortingOption = computed(() => {
    return this.state().selectedSortingOption;
  });
  private readonly stateKey = 'joinedSpacesState';
  private readonly spaceListQuery: Signal<SpaceListQuery>;
  private readonly cursor = signal<string | undefined>(undefined);
  // text search
  private readonly textSearchQuery = signal<string | undefined>(undefined);
  // description
  private readonly gridViewDescriptionHeadlineMinWords = 1;
  private readonly gridViewDescriptionHeadlineMaxWords = 20;
  private readonly gridViewDescriptionHeadlineMaxFragments = 1;
  private readonly gridViewDescriptionSummaryCutoff = 250;
  private readonly listViewDescriptionHeadlineMinWords = 1;
  private readonly listViewDescriptionHeadlineMaxWords = 25;
  private readonly listViewDescriptionHeadlineMaxFragments = 5;
  private readonly listViewDescriptionSummaryCutoff = 1000;
  private readonly descriptionHeadlineMinWords = computed(() =>
    this.screen.smallerThanPhone() || this.gridViewActive()
      ? this.gridViewDescriptionHeadlineMinWords
      : this.listViewDescriptionHeadlineMinWords,
  );
  private readonly descriptionHeadlineMaxWords = computed(() =>
    this.screen.smallerThanPhone() || this.gridViewActive()
      ? this.gridViewDescriptionHeadlineMaxWords
      : this.listViewDescriptionHeadlineMaxWords,
  );
  private readonly descriptionHeadlineMaxFragments = computed(() =>
    this.screen.smallerThanPhone() || this.gridViewActive()
      ? this.gridViewDescriptionHeadlineMaxFragments
      : this.listViewDescriptionHeadlineMaxFragments,
  );
  private readonly descriptionSummaryCutoff = computed(() =>
    this.screen.smallerThanPhone() || this.gridViewActive()
      ? this.gridViewDescriptionSummaryCutoff
      : this.listViewDescriptionSummaryCutoff,
  );
  // limit
  private readonly gridViewSpacesLimit = 50;
  private readonly listViewSpacesLimit = 20;
  private readonly spacesLimit = computed(() =>
    this.gridViewActive() ? this.gridViewSpacesLimit : this.listViewSpacesLimit,
  );

  constructor() {
    const rawState = localStorage.getItem(this.stateKey);
    const savedState = rawState ? (JSON.parse(rawState) as State) : null;
    if (savedState === null) {
      this.state = signal(this.defaultState);
    } else {
      this.state = signal(savedState);
    }

    this.spaceListQuery = computed(() => {
      return {
        userIsMember: true,
        textSearchQuery: this.textSearchQuery(),
        descriptionHeadlineOptions:
          this.textSearchQuery() !== undefined
            ? {
                headlineMinWords: this.descriptionHeadlineMinWords(),
                headlineMaxWords: this.descriptionHeadlineMaxWords(),
                headlineMaxFragments: this.descriptionHeadlineMaxFragments(),
              }
            : undefined,
        descriptionSummaryCutoff:
          this.textSearchQuery() === undefined ? this.descriptionSummaryCutoff() : undefined,
        fieldsToInclude: [
          'members_statistics',
          ...((this.displayOrganizer() ? ['organizer'] : []) as SpaceListOptionalField[]),
        ],
        sortRules: [this.selectedSortingOption()],
        cursor: this.cursor(),
        limit: this.spacesLimit(),
      };
    });
  }

  ngOnInit() {
    this.loadSpaces();
  }

  protected toggleGridView(): void {
    this.setState({ ...this.state(), gridViewActive: !this.gridViewActive() });
  }

  protected showSpaceCreationForm(): void {
    this.spaceCreationFormVisible = true;
  }

  protected applySearchQuery(searchQuery: string): void {
    this.textSearchQuery.set(searchQuery);
    // FIXME [performance] load spaces... -> debounce
  }

  protected applySortCriteria(selectChangeEvent: SelectChangeEvent): void {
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
      this.setState({
        ...this.state(),
        selectedSortingOption: {
          sortField: sortField,
          sortDirection: sortDirection,
        },
      });
    }
    this.loadSpaces();
  }

  protected onSpaceCreated(space: Space) {
    this.spaceCreationFormVisible = false;
    this.loadSpaces();
  }

  protected loadSpaces(): void {
    this.spaceService.listSpaces(this.spaceListQuery()).subscribe(spaces => {
      this.spaces.set(spaces.page.items ?? []);
      this.cursor.set(spaces.page.nextCursor);
      this.userCanCreateSpace.set(spaces.capabilities.canCreateSpace.value);
    });
  }

  protected loadMoreSpaces(): void {
    const query = this.spaceListQuery();
    if (query.cursor) {
      this.spaceService.listSpaces(query).subscribe(spaces => {
        this.spaces.update(currSpaces => [...currSpaces, ...(spaces.page.items ?? [])]);
        this.cursor.set(spaces.page.nextCursor);
      });
    }
  }

  private setState(updatedState: State) {
    this.state.set(updatedState);
    localStorage.setItem(this.stateKey, JSON.stringify(updatedState));
  }
}
