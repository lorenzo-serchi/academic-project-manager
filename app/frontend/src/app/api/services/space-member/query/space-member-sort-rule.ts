/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface SpaceMemberSortRule {
  sortField: SpaceMemberSortField;
  sortDirection: SortDirection;
}

export enum SpaceMemberSortField {
  LastName = 'last name',
  JoinedAt = 'joined at',
}
