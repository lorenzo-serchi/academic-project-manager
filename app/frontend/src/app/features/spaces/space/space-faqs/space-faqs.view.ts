/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { Accordion, AccordionContent, AccordionHeader, AccordionPanel } from 'primeng/accordion';
import { DatePipe } from '@angular/common';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Panel } from 'primeng/panel';
import { FaqsService } from '../../../../core/services/faqs/faqs.service';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { LabelComponent } from '../../../../shared/components/label/label.component';
import { FaqSummary } from '../../../../shared/model/faq/faq-summary';
import { SortDirection } from '../../../../shared/model/sort-direction';
import { FaqSortField } from '../../../../shared/model/faq/FaqSortRule';
import { Page } from '../../../../shared/model/page';

@Component({
  selector: 'app-space-faqs',
  imports: [
    Accordion,
    AccordionContent,
    AccordionHeader,
    AccordionPanel,
    DatePipe,
    InfiniteScrollDirective,
    Panel,
    LabelComponent,
    RouterLink,
  ],
  templateUrl: './space-faqs.view.html',
  styleUrl: './space-faqs.view.css',
})
export class SpaceFaqsView implements OnInit {
  faqs: FaqSummary[] = [];
  private faqsCursor: string | undefined;
  private spaceId: string | undefined;
  private readonly faqsService = inject(FaqsService);
  private readonly route = inject(ActivatedRoute);

  ngOnInit() {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) {
      throw new Error('Space id not found');
    }
    // FIXME: [ux] this causes a page flash
    this.loadFaqs();
  }

  loadMoreFaqs() {
    if (this.faqsCursor) {
      this.loadFaqs();
    }
  }

  loadFaqs() {
    this.faqsService
      .listFaqs({
        space_id: this.spaceId,
        sort: [
          {
            sortDirection: SortDirection.Desc,
            sortField: FaqSortField.CreatedAt,
          },
        ],
        cursor: this.faqsCursor,
      })
      .subscribe({
        next: (page: Page<FaqSummary>) => {
          this.faqs.push(...(page.data ?? []));
          this.faqsCursor = page.nextCursor;
        },
      });
  }
}
