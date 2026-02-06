/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface UserSortRule {
  sortDirection: SortDirection;
  sortField: UserSortField;
}

export enum UserSortField {
  LastName = 'LastName',
  CreatedAt = 'CreatedAt',
}
