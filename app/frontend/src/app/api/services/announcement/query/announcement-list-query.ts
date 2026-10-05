/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AnnouncementSortRule } from './announcement-sort-rule';
import { ListQuery } from '../../../../types/list-query';

export interface AnnouncementListQuery extends ListQuery {
  spaceId?: string;
  titleContains?: string;
  messageContains?: string;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  sortRules?: AnnouncementSortRule[];
}
