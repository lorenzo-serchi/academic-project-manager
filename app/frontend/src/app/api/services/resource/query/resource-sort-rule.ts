/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface ResourceSortRule {
  sortField: ResourceSortField;
  sortDirection: SortDirection;
}

export enum ResourceSortField {
  Depth = 'Depth',
  Name = 'Name',
  Size = 'Size',
  CreatedAt = 'CreatedAt',
}
