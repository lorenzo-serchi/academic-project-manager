/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface RequestSortRule {
  sortField: RequestSortField;
  sortDirection: SortDirection;
}

export enum RequestSortField {
  CreatedAt = 'creation date',
}
