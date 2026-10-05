/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface TeamMemberSortRule {
  sortField: TeamMemberSortField;
  sortDirection: SortDirection;
}

export enum TeamMemberSortField {
  JoinedAt = 'joined at',
}
