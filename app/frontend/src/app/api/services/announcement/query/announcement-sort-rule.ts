/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface AnnouncementSortRule {
  sortField: AnnouncementSortField;
  sortDirection: SortDirection;
}

export enum AnnouncementSortField {
  CreatedAt = 'CreatedAt',
}
