/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSortRule } from './user-sort-rule';
import { UserRole } from '../../../../types/domain/user/user-role';
import { ListQuery } from '../../../../types/list-query';
import { UserListOptionalField } from './user-list-optional-field';

export interface UserListQuery extends ListQuery {
  idIn?: string[];
  fullNameContains?: string;
  firstName?: string;
  lastName?: string;
  emailVerified?: boolean;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  role?: UserRole;
  sortRules?: UserSortRule[];
  fieldsToInclude?: UserListOptionalField[];
}
