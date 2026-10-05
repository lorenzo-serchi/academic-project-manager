/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface LabelSortRule {
  sortField: LabelSortField;
  sortDirection: SortDirection;
}

export enum LabelSortField {
  Name = 'Name',
  CreatedAt = 'CreatedAt',
}
