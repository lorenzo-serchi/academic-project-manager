/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { FaqsApi } from '../../api/generated/services/faqs-api';
import { map, Observable } from 'rxjs';
import { ListFaqs$Params } from '../../api/generated/fn/faqs/list-faqs';
import { FaqMapper } from '../../api/mappers/faq/faq.mapper';
import { ListFaqsQuery } from '../../../shared/model/faq/list-faqs-query';
import { Page } from '../../../shared/model/page';
import { FaqSummary } from '../../../shared/model/faq/faq-summary';

@Injectable({
  providedIn: 'root',
})
export class FaqsService {
  private readonly faqsApi = inject(FaqsApi);
  private readonly faqMapper = inject(FaqMapper);

  listFaqs(query?: ListFaqsQuery): Observable<Page<FaqSummary>> {
    const params: ListFaqs$Params | undefined = this.faqMapper.toDto(query);
    return this.faqsApi
      .listFaqs(params)
      .pipe(map(faqPageDto => this.faqMapper.toDomainPage(faqPageDto)));
  }
}
