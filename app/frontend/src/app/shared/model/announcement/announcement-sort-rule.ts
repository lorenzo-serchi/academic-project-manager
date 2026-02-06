/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface AnnouncementSortRule {
  sortDirection: SortDirection;
  sortField: AnnouncementSortField;
}

export enum AnnouncementSortField {
  CreatedAt = 'CreatedAt',
}
