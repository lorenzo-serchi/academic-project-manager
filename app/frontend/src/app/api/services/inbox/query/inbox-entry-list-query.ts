/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { InboxEntrySortRule } from './inbox-entry-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { UpdateType } from '../../../../types/domain/inbox-entry/update-type';

export interface InboxEntryListQuery extends ListQuery {
  typeIn?: UpdateType[];
  seen?: boolean;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  sortRules?: InboxEntrySortRule[];
}
