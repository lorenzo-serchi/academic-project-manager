/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicUrgency } from '../../../../types/domain/topic/topic-urgency';
import { TopicSortRule } from './topic-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { TopicMessageSortRule } from '../../topic-message/query/topic-message-sort-rule';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { TopicListOptionalField } from './topic-list-optional-field';
import { TextSearchHeadlineOptions } from '../../../../types/text-search-headline-options';

export interface TopicListQuery extends ListQuery {
  textSearchQuery?: string;
  assignmentIdIn?: string[];
  urgencyGte?: TopicUrgency;
  urgencyLt?: TopicUrgency;
  activeAfterOrAt?: Date;
  activeBefore?: Date;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  labelIdIn?: string[];
  sortRules?: TopicSortRule[];
  rootMessagesSortRules?: TopicMessageSortRule[];
  rootMessagesLimit?: number;
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
  bodySummaryCutoff?: number;
  bodyHeadlineOptions?: TextSearchHeadlineOptions;
  fieldsToInclude?: TopicListOptionalField[];
}
