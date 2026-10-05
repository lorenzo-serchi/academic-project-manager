/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { FaqsPageDto } from '../generated/models/faqs-page-dto';
import { Page } from '../../types/page';
import { Faq } from '../../types/domain/faq/faq';
import { FaqDto } from '../generated/models/faq-dto';
import { FaqResponseDto } from '../generated/models/faq-response-dto';
import { FaqListQuery } from '../services/faq/query/faq-list-query';
import { ListFaqs$Params } from '../generated/fn/faqs/list-faqs';
import { FaqCapabilitiesDto } from '../generated/models/faq-capabilities-dto';
import { FaqCapabilities } from '../../types/domain/faq/faq-capabilities';
import { FaqListOptionalField } from '../services/faq/query/faq-list-optional-field';
import { FaqListOptionalFieldDto } from '../generated/models/faq-list-optional-field-dto';
import { FaqSortField, FaqSortRule } from '../services/faq/query/faq-sort-rule';
import { FaqSortRuleDto } from '../generated/models/faq-sort-rule-dto';
import { FaqSortFieldDto } from '../generated/models/faq-sort-field-dto';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { toSortRuleDto } from './util/sort-rule-mapping';
import { toDomainCapability } from './util/capability-mapping';
import { toDomainLabelPage, toLabelSortRulesDto } from './label-mapping';

export function toDomainFaqPage(pageDto: FaqsPageDto): Page<Faq> {
  return toDomainPage(pageDto, (faqDto: FaqDto) => toDomainFaq({ faq: faqDto }));
}

export function toDomainFaq({ faq: faqDto, capabilities: capabilitiesDto }: FaqResponseDto): Faq {
  return {
    id: faqDto.id,
    spaceId: faqDto.spaceId,
    question: faqDto.question,
    answer: faqDto.answer,
    drafted: faqDto.drafted,
    createdAt: new Date(faqDto.createdAt),
    modifiedAt: faqDto.modifiedAt !== null ? new Date(faqDto.modifiedAt) : null,
    labels: faqDto.labels !== undefined ? toDomainLabelPage(faqDto.labels) : undefined,
    capabilities:
      capabilitiesDto !== undefined ? toDomainFaqCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainFaqCapabilities(capabilitiesDto: FaqCapabilitiesDto): FaqCapabilities {
  return {
    canAddLabels: toDomainCapability(capabilitiesDto.canAddLabels),
    canChangeAnswer: toDomainCapability(capabilitiesDto.canChangeAnswer),
    canChangeQuestion: toDomainCapability(capabilitiesDto.canChangeQuestion),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
    canDraft: toDomainCapability(capabilitiesDto.canDraft),
    canRemoveLabels: toDomainCapability(capabilitiesDto.canRemoveLabels),
    canUnDraft: toDomainCapability(capabilitiesDto.canUnDraft),
  };
}

export function toFaqListDto(listQuery?: FaqListQuery): ListFaqs$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    space_id: listQuery.spaceId,
    drafted: listQuery.drafted,
    sort: toFaqSortRulesDto(listQuery.sortRules),
    include: listQuery.fieldsToInclude?.map(toListOptionalFieldDto),
    labels_limit: listQuery.labelsLimit,
    sort_labels: toLabelSortRulesDto(listQuery.labelsSortRules),
    answer_summary_cutoff: listQuery.answerSummaryCutoff,
    answer_headline_max_words: listQuery.answerHeadlineOptions?.headlineMaxWords,
    answer_headline_min_words: listQuery.answerHeadlineOptions?.headlineMinWords,
    answer_headline_max_fragments: listQuery.answerHeadlineOptions?.headlineMaxFragments,
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toFaqSortRulesDto(sortRules?: FaqSortRule[]): FaqSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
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

function toListOptionalFieldDto(optionalField: FaqListOptionalField): FaqListOptionalFieldDto {
  switch (optionalField) {
    case FaqListOptionalField.Labels:
      return FaqListOptionalFieldDto.Labels;
  }
}
