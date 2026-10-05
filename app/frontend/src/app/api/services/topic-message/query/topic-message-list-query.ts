/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicMessageSortRule } from './topic-message-sort-rule';
import { ListQuery } from '../../../../types/list-query';

export interface TopicMessageListQuery extends ListQuery {
  topicId?: string;
  parentMessageId?: string;
  sort?: TopicMessageSortRule[];
}
