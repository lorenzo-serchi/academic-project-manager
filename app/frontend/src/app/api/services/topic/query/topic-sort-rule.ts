/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface TopicSortRule {
  sortDirection: SortDirection;
  sortField: TopicSortField;
}

export enum TopicSortField {
  LastActiveAt = 'last_active_at',
  CreatedAt = 'created_at',
}
