/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AnnouncementSortRule } from './announcement-sort-rule';
import { PaginationDirection } from '../pagination-direction';

export interface ListAnnouncementsQuery {
  title_contains?: string;
  created_after?: Date;
  created_before?: Date;
  message_contains?: string;
  space_id?: string;
  sort?: AnnouncementSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
