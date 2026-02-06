/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { AnnouncementsService } from '../../../../core/services/announcements/announcements.service';
import { ActivatedRoute } from '@angular/router';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { DatePipe } from '@angular/common';
import { Accordion, AccordionContent, AccordionHeader, AccordionPanel } from 'primeng/accordion';
import { Skeleton } from 'primeng/skeleton';
import { Announcement } from '../../../../shared/model/announcement/announcement';
import { SortDirection } from '../../../../shared/model/sort-direction';
import { AnnouncementSortField } from '../../../../shared/model/announcement/announcement-sort-rule';
import { Page } from '../../../../shared/model/page';

@Component({
  selector: 'app-space-home',
  imports: [
    Fieldset,
    Panel,
    InfiniteScrollDirective,
    DatePipe,
    Accordion,
    AccordionPanel,
    AccordionContent,
    AccordionHeader,
    Skeleton,
  ],
  templateUrl: './space-home.view.html',
  styleUrl: './space-home.view.css',
})
export class SpaceHomeView implements OnInit {
  announcements: Announcement[] = [];
  dataLoading = true;
  private announcementsCursor: string | undefined;
  private spaceId: string | undefined;
  private readonly announcementsService = inject(AnnouncementsService);
  private readonly route = inject(ActivatedRoute);

  ngOnInit() {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) {
      throw new Error('Space id not found');
    }
    this.loadAnnouncements();
    this.dataLoading = false;
  }

  loadMoreAnnouncements() {
    if (this.announcementsCursor) {
      this.loadAnnouncements();
    }
  }

  loadAnnouncements() {
    this.announcementsService
      .listAnnouncements({
        space_id: this.spaceId,
        sort: [
          {
            sortDirection: SortDirection.Desc,
            sortField: AnnouncementSortField.CreatedAt,
          },
        ],
        limit: 10,
        cursor: this.announcementsCursor,
      })
      .subscribe({
        next: (page: Page<Announcement>) => {
          this.announcements.push(...(page.data ?? []));
          this.announcementsCursor = page.nextCursor;
        },
      });
  }
}
