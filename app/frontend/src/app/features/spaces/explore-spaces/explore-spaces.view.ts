/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject } from '@angular/core';
import { SplitterModule } from 'primeng/splitter';

import { SpaceDetailComponent } from './detail/space-detail.component';
import { SpaceListComponent } from './list/space-list.component';
import { Space } from '../../../types/domain/space/space';
import { FormsModule } from '@angular/forms';
import { LayoutService } from '../../../core/services/layout/layout.service';
import { NgTemplateOutlet } from '@angular/common';
import { SpaceService } from '../../../api/services/space/space.service';
import { MaterialSymbol } from '../../../types/material-symbol';
import { ButtonDirective } from 'primeng/button';

@Component({
  selector: 'app-explore-spaces',
  imports: [
    SpaceDetailComponent,
    SplitterModule,
    SpaceListComponent,
    FormsModule,
    NgTemplateOutlet,
    ButtonDirective,
  ],
  templateUrl: './explore-spaces.view.html',
  styleUrl: './explore-spaces.view.css',
})
export class ExploreSpacesView {
  protected readonly screen = inject(LayoutService);
  protected readonly MaterialSymbol = MaterialSymbol;
  protected selectedSpace?: Space;
  private readonly spaceService = inject(SpaceService);

  protected onSelectionChange(space?: Space) {
    if (space === undefined) {
      this.selectedSpace = undefined;
    } else {
      this.spaceService
        .getSpace({
          id: space.id,
          fetchOptions: {
            fieldsToInclude: ['organizer', 'membership', 'canJoin_capability'],
          },
        })
        .subscribe((space: Space) => (this.selectedSpace = space));
    }
  }
}
