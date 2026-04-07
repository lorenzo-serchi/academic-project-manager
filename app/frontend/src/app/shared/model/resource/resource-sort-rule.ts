/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface ResourceSortRule {
  sortDirection: SortDirection;
  sortField: ResourceSortField;
}

export enum ResourceSortField {
  Name = 'Name',
  Size = 'Size',
  CreatedAt = 'CreatedAt',
}
