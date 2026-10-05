/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface FaqSortRule {
  sortField: FaqSortField;
  sortDirection: SortDirection;
}

export enum FaqSortField {
  Question = 'Question',
  CreatedAt = 'CreatedAt',
}
