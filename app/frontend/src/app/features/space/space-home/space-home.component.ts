/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, ElementRef, inject, OnInit, Renderer2, signal } from '@angular/core';
import { Fieldset } from 'primeng/fieldset';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Accordion, AccordionContent, AccordionHeader, AccordionPanel } from 'primeng/accordion';
import { SortDirection } from '../../../types/sort-direction';
import { Button, ButtonDirective } from 'primeng/button';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Textarea } from 'primeng/textarea';
import { subDays } from 'date-fns';
import { RelativeTimePipe } from '../../../shared/pipes/relative-time.pipe';
import { MaterialSymbol } from '../../../types/material-symbol';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { SpaceService } from '../../../api/services/space/space.service';
import { AnnouncementService } from '../../../api/services/announcement/announcement.service';
import { AnnouncementSortField } from '../../../api/services/announcement/query/announcement-sort-rule';
import { AnnouncementListQuery } from '../../../api/services/announcement/query/announcement-list-query';
import { Announcement } from '../../../types/domain/announcement/announcement';
import { AnnouncementCreationDialogComponent } from '../announcement-creation-dialog/announcement-creation-dialog.component';

@Component({
  selector: 'app-space-home',
  imports: [
    Fieldset,
    InfiniteScrollDirective,
    Accordion,
    AccordionPanel,
    AccordionContent,
    AccordionHeader,
    Button,
    ReactiveFormsModule,
    Textarea,
    RelativeTimePipe,
    FormsModule,
    AnnouncementCreationDialogComponent,
    ButtonDirective,
  ],
  templateUrl: './space-home.component.html',
  styleUrl: './space-home.component.css',
})
export class SpaceHomeComponent implements OnInit {
  protected readonly MaterialSymbol = MaterialSymbol;
  // description update
  protected userCanChangeDescription = computed(
    () => this.space()?.capabilities?.canChangeDescription?.value,
  );
  protected isChangingDescription = false;
  protected updatedDescription: string | undefined;
  // announcements
  protected userCanCreateAnnouncements = computed(
    () => this.space()?.capabilities?.canCreateAnnouncement?.value,
  );
  protected readonly announcements = signal<Announcement[]>([]);
  protected announcementAgeDays = 7;
  protected announcementCreationFormVisible = signal<boolean>(false);
  private readonly spaceService = inject(SpaceService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  protected readonly space = this.activeSpaceStore.space;
  private readonly renderer = inject(Renderer2);
  private readonly elRef = inject(ElementRef);
  private readonly announcementService = inject(AnnouncementService);
  private readonly announcementListQuery: AnnouncementListQuery;

  constructor() {
    this.announcementListQuery = {
      spaceId: this.space()?.id,
      createdAfterOrAt: subDays(Date.now(), this.announcementAgeDays),
      sortRules: [
        {
          sortDirection: SortDirection.Desc,
          sortField: AnnouncementSortField.CreatedAt,
        },
      ],
      limit: 15,
    };
    this.updatedDescription = this.space()?.description;
  }

  ngOnInit(): void {
    this.activeSpaceStore.requireFields([
      'canChangeDescription_capability',
      'canCreateAnnouncement_capability',
    ]);
    this.loadAnnouncements();
  }

  protected startChangingDescription(): void {
    this.isChangingDescription = true;
  }

  protected stopChangingDescription(): void {
    this.isChangingDescription = false;
    this.updatedDescription = this.space()?.description;
  }

  protected updateDescription(): void {
    const space = this.space();
    this.isChangingDescription = false;
    if (space === null) {
      console.warn('Space is not set');
    } else if (space.description !== this.updatedDescription) {
      this.spaceService
        .updateSpace(space.id, {
          description: this.updatedDescription,
        })
        .subscribe(updatedSpace => {
          this.activeSpaceStore.set(updatedSpace);
        });
    }
  }

  protected onAnnouncementCreated(): void {
    this.announcementCreationFormVisible.set(false);
    this.loadAnnouncements();
  }

  protected applyAnnouncementAgeFilter(days: number): void {
    this.announcementAgeDays = days;
    this.announcementListQuery.createdAfterOrAt = subDays(Date.now(), days);
    this.loadAnnouncements();
  }

  protected loadMoreAnnouncements(): void {
    if (this.announcementListQuery.cursor) {
      this.announcementService
        .listAnnouncements(this.announcementListQuery)
        .subscribe(announcementsPage => {
          this.announcements.update(announcements => {
            announcements.push(...(announcementsPage.items ?? []));
            return announcements;
          });
          this.announcementListQuery.cursor = announcementsPage.nextCursor;
        });
    }
  }

  private loadAnnouncements(): void {
    const host = this.elRef.nativeElement.querySelector('.announcements');
    this.renderer.setProperty(host, 'scrollTop', 0);
    this.announcementListQuery.cursor = undefined;
    this.announcementService
      .listAnnouncements(this.announcementListQuery)
      .subscribe(announcementsPage => {
        this.announcements.set(announcementsPage.items ?? []);
        this.announcementListQuery.cursor = announcementsPage.nextCursor;
      });
  }
}
