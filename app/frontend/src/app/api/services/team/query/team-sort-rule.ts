/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface TeamSortRule {
  sortField: TeamSortField;
  sortDirection: SortDirection;
}

export enum TeamSortField {
  LastActiveAt = 'last activity',
  CreatedAt = 'creation date',
  MembersCount = 'size',
}
