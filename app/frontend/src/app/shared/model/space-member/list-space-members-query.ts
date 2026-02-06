/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from './space-role';
import { SpaceMemberSortRule } from './space-member-sort-rule';
import { PaginationDirection } from '../pagination-direction';

export interface ListSpaceMembersQuery {
  available_advisable_tasks?: number;
  full_name_contains?: string;
  joined_after?: Date;
  joined_before?: Date;
  space_id_in?: string[];
  space_role?: SpaceRole;
  sort?: SpaceMemberSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
