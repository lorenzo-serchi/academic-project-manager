/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { FaqSortRule } from './faq-sort-rule';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { TextSearchHeadlineOptions } from '../../../../types/text-search-headline-options';
import { ListQuery } from '../../../../types/list-query';
import { FaqListOptionalField } from './faq-list-optional-field';

export interface FaqListQuery extends ListQuery {
  textSearchQuery?: string;
  spaceId?: string;
  drafted?: boolean;
  labelIdIn?: string[];
  sortRules?: FaqSortRule[];
  fieldsToInclude?: FaqListOptionalField[];
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
  answerSummaryCutoff?: number;
  answerHeadlineOptions?: TextSearchHeadlineOptions;
}
