/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface UpdateSortRule {
  sortDirection: SortDirection;
  sortField: UpdateSortField;
}

export enum UpdateSortField {
  CreatedAt = 'CreatedAt',
}
