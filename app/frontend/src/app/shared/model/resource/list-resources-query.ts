/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { ResourceSortRule } from './resource-sort-rule';

export interface ListResourcesQuery {
  assignment_in?: string[];
  created_after?: Date;
  created_before?: Date;
  creator_user_id?: string;
  label_in?: string[];
  media_type?: string;
  name_contains?: string;
  parent_folder?: string;
  path?: string;
  published?: boolean;
  root_only?: boolean;
  score_gte?: number;
  score_lt?: number;
  sort?: ResourceSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
