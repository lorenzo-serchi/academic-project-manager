/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface SpaceMemberSortRule {
  sortDirection: SortDirection;
  sortField: SpaceMemberSortField;
}

export enum SpaceMemberSortField {
  LastName = 'LastName',
  JoinedAt = 'JoineAt',
}
