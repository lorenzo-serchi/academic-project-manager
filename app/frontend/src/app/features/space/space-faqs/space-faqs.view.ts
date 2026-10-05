/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { Accordion, AccordionContent, AccordionHeader, AccordionPanel } from 'primeng/accordion';
import { DatePipe } from '@angular/common';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Panel } from 'primeng/panel';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { LabelComponent } from '../../../shared/components/domain/label/label.component';
import { SortDirection } from '../../../types/sort-direction';
import { Page } from '../../../types/page';
import { Faq } from '../../../types/domain/faq/faq';
import { FaqService } from '../../../api/services/faq/faq.service';
import { FaqSortField } from '../../../api/services/faq/query/faq-sort-rule';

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
  faqs: Faq[] = [];
  private faqsCursor: string | undefined;
  private spaceId: string | undefined;
  private readonly faqService = inject(FaqService);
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
    this.faqService
      .listFaqs({
        spaceId: this.spaceId,
        sortRules: [
          {
            sortDirection: SortDirection.Desc,
            sortField: FaqSortField.CreatedAt,
          },
        ],
        cursor: this.faqsCursor,
      })
      .subscribe({
        next: (page: Page<Faq>) => {
          this.faqs.push(...(page.items ?? []));
          this.faqsCursor = page.nextCursor;
        },
      });
  }
}
