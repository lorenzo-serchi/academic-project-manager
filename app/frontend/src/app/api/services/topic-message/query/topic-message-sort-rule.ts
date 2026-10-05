/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface TopicMessageSortRule {
  sortDirection: SortDirection;
  sortField: TopicMessageSortField;
}

export enum TopicMessageSortField {
  CreatedAt = 'Creation date',
}
