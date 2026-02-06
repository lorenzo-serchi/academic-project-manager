/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface SpaceSortRule {
  sortDirection: SortDirection;
  sortField: SpaceSortField;
}

export enum SpaceSortField {
  Name = 'Name',
  CreatedAt = 'CreatedAt',
  MembersCount = 'MembersCount',
}

export function toSpaceSortField(field: string): SpaceSortField {
  return SpaceSortField[field as keyof typeof SpaceSortField];
}
