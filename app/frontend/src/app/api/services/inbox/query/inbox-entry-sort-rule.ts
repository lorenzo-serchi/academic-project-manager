/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface InboxEntrySortRule {
  sortField: InboxEntrySortField;
  sortDirection: SortDirection;
}

export enum InboxEntrySortField {
  CreatedAt = 'CreatedAt',
}
