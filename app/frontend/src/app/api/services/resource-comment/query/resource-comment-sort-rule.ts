/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface ResourceCommentSortRule {
  sortField: ResourceCommentSortField;
  sortDirection: SortDirection;
}

export enum ResourceCommentSortField {
  CreatedAt = 'CreatedAt',
}
