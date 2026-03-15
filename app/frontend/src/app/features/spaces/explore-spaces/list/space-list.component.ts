/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input, output, signal } from '@angular/core';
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
import { UserCardComponent } from '../../../../shared/components/user-card/user-card.component';
import { UserSummary } from '../../../../shared/model/user/user-summary';
import { SpaceSummary } from '../../../../shared/model/space/space-summary';
import { DompurifyPipe } from '../../../../core/pipes/dompurify.pipe';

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
  ],
  templateUrl: './space-list.component.html',
  styleUrl: './space-list.component.css',
})
export class SpaceListComponent {
  spaces = input.required<SpaceSummary[]>();
  professors = input<UserSummary[]>([]);
  selectedSpace = signal<SpaceSummary | undefined>(undefined);
  spaceSelected = output<SpaceSummary>();
  loadMoreSpacesRequested = output<void>();

  onSelectionChange(spaceSummary: SpaceSummary) {
    this.selectedSpace.set(spaceSummary);
    this.spaceSelected.emit(spaceSummary);
  }

  loadMoreSpaces() {
    this.loadMoreSpacesRequested.emit();
  }
}
