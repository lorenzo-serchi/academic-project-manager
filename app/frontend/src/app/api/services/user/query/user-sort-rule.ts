/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface UserSortRule {
  sortField: UserSortField;
  sortDirection: SortDirection;
}

export enum UserSortField {
  LastName = 'last name',
  CreatedAt = 'created at',
}
