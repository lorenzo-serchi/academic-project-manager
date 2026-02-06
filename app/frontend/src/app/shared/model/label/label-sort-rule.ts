/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface LabelSortRule {
  sortDirection: SortDirection;
  sortField: LabelSortField;
}

export enum LabelSortField {
  Name = 'Name',
  CreatedAt = 'CreatedAt',
}
