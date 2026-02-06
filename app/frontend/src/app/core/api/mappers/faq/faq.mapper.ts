/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { FaqsPageDto } from '../../generated/models/faqs-page-dto';
import { FaqSummaryDto } from '../../generated/models/faq-summary-dto';
import { ListFaqs$Params } from '../../generated/fn/faqs/list-faqs';
import { SortRuleMapper } from '../sort-rule.mapper';
import { PaginationMapper } from '../pagination.mapper';
import { FaqSortRuleDto } from '../../generated/models/faq-sort-rule-dto';
import { FaqSortFieldDto } from '../../generated/models';
import { LabelMapper } from '../label/label.mapper';
import { FaqSummary } from '../../../../shared/model/faq/faq-summary';
import { Page } from '../../../../shared/model/page';
import { ListFaqsQuery } from '../../../../shared/model/faq/list-faqs-query';
import { FaqSortField, FaqSortRule } from '../../../../shared/model/faq/FaqSortRule';

@Injectable({
  providedIn: 'root',
})
export class FaqMapper {
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  private readonly labelMapper = inject(LabelMapper);

  toDomainPage(pageDto: FaqsPageDto): Page<FaqSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(faqDto => this.toDomainSummary(faqDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomainSummary(faqSummaryDto: FaqSummaryDto): FaqSummary {
    return {
      id: faqSummaryDto.id,
      question: faqSummaryDto.question,
      answerSummary: faqSummaryDto.answerSummary,
      drafted: faqSummaryDto.drafted,
      modifiedAt: new Date(faqSummaryDto.modifiedAt),
      labels: faqSummaryDto.labels.map(labelDto => this.labelMapper.toDomainSummary(labelDto)),
    };
  }

  toDto(query: ListFaqsQuery | undefined): ListFaqs$Params | undefined {
    if (query === undefined) return undefined;
    return {
      space_id: query.space_id,
      drafted: query.drafted,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: FaqSortRule[] | undefined): FaqSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case FaqSortField.Question:
              return FaqSortFieldDto.Question;
            case FaqSortField.CreatedAt:
              return FaqSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
