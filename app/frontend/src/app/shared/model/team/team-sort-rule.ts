/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface TeamSortRule {
  sortDirection: SortDirection;
  sortField: TeamSortField;
}

export enum TeamSortField {
  LastActiveAt = 'LastActiveAt',
  CreatedAt = 'CreatedAt',
}

export function toTeamSortField(field: string): TeamSortField {
  return TeamSortField[field as keyof typeof TeamSortField];
}
