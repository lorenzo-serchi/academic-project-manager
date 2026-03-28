/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { TeamSortRule } from './team-sort-rule';

export interface ListTeamsQuery {
  created_after?: Date;
  created_before?: Date;
  member?: boolean;
  leader?: boolean;
  verified?: boolean;
  member_name_contains?: string;
  space_id_in?: string[];
  sort?: TeamSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
