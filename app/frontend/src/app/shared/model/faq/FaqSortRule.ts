/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface FaqSortRule {
  sortDirection: SortDirection;
  sortField: FaqSortField;
}

export enum FaqSortField {
  Question = 'Question',
  CreatedAt = 'CreatedAt',
}
