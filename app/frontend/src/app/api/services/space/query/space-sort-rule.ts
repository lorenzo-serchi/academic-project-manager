/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface SpaceSortRule {
  sortDirection: SortDirection;
  sortField: SpaceSortField;
}

export enum SpaceSortField {
  Name = 'name',
  CreatedAt = 'creation date',
  MembersCount = 'members count',
}
