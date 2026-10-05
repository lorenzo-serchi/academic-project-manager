/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { listFaqs, ListFaqs$Params } from '../../generated/fn/faqs/list-faqs';
import { FaqListQuery } from './query/faq-list-query';
import { Page } from '../../../types/page';
import { Faq } from '../../../types/domain/faq/faq';
import { Api } from '../../generated/api';
import { toDomainFaqPage, toFaqListDto } from '../../mappers/faq-mapping';

@Injectable({
  providedIn: 'root',
})
export class FaqService {
  private readonly api = inject(Api);

  listFaqs(listQuery?: FaqListQuery): Observable<Page<Faq>> {
    const params: ListFaqs$Params | undefined = toFaqListDto(listQuery);
    return this.api.invoke(listFaqs, params).pipe(map(toDomainFaqPage));
  }
}
