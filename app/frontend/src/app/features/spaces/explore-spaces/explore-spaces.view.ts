/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, OnInit } from '@angular/core';
import { SplitterModule } from 'primeng/splitter';

import { SpaceDetailComponent } from './detail/space-detail.component';
import { SpaceListComponent } from './list/space-list.component';
import { SpaceSearchComponent } from './search/space-search.component';
import { SpacesService } from '../../../core/services/spaces/spaces.service';
import { UsersService } from '../../../core/services/users/users.service';
import { UserSummary } from '../../../shared/model/user/user-summary';
import { Page } from '../../../shared/model/page';
import { Space } from '../../../shared/model/space/space';
import { ListSpacesQuery } from '../../../shared/model/space/list-spaces-query';
import { UserRole } from '../../../shared/model/user/user-role';

@Component({
  selector: 'app-explore-spaces',
  imports: [SpaceSearchComponent, SpaceDetailComponent, SplitterModule, SpaceListComponent],
  templateUrl: './explore-spaces.view.html',
  styleUrl: './explore-spaces.view.css',
})
export class ExploreSpacesView implements OnInit {
  professorsInitialPage = input.required<Page<UserSummary>>();
  spaces: Space[] = [];
  professors: UserSummary[] = [];
  selectedSpace: Space | undefined;
  private spacesCursor: string | undefined;
  private professorsCursor: string | undefined;
  private readonly spacesLimit = 40;
  private readonly professorsLimit = 10;
  private readonly spacesService = inject(SpacesService);
  private readonly usersService = inject(UsersService);

  ngOnInit(): void {
    this.professors = this.professorsInitialPage().data;
    this.professorsCursor = this.professorsInitialPage().nextCursor;
  }

  onSelectionChange(space: Space) {
    this.selectedSpace = space;
  }

  loadMoreProfessors() {
    if (this.professorsCursor) {
      this.loadProfessors(this.professorsCursor);
    }
  }

  loadSpaces(query: ListSpacesQuery) {
    this.spaces = [];
    this.spacesCursor = undefined;
    this._loadSpaces(query);
  }

  loadMoreSpaces(query: ListSpacesQuery) {
    if (this.spacesCursor) {
      query.cursor = this.spacesCursor;
      this._loadSpaces(query);
    }
  }

  private loadProfessors(nextCursor: string | undefined) {
    this.usersService
      .listUsers({
        role: UserRole.Professor,
        cursor: nextCursor,
        limit: this.professorsLimit,
      })
      .subscribe({
        next: (page: Page<UserSummary>) => {
          this.professors = page.data;
          this.professorsCursor = page.nextCursor;
        },
      });
  }

  private _loadSpaces(query: ListSpacesQuery) {
    query.member = false;
    query.limit = this.spacesLimit;
    this.spacesService.listSpaces(query).subscribe({
      next: (page: Page<Space>) => {
        this.spaces.push(...(page.data ?? []));
        this.spacesCursor = page.nextCursor;
      },
    });
  }
}
