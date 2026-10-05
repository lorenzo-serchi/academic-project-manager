/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicMessageSortRule } from '../../topic-message/query/topic-message-sort-rule';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { TopicFetchOptionalField } from './topic-fetch-optional-field';

export interface TopicFetchOptions {
  rootMessagesSortRules?: TopicMessageSortRule[];
  rootMessagesLimit?: number;
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
  fieldsToInclude?: TopicFetchOptionalField[];
}
