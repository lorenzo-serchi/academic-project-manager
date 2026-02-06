/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { UserSortRule } from './user-sort-rule';
import { UserRole } from './user-role';

export interface ListUsersQuery {
  ids?: string[];
  created_after?: Date;
  created_before?: Date;
  email_verified?: boolean;
  first_name?: string;
  last_name?: string;
  name_contains?: string;
  role?: UserRole;
  sort?: UserSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
