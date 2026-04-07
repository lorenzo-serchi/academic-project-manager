/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { AssignmentSortRule } from './assignment-sort-rule';

export interface ListAssignmentsQuery {
  space_id_in?: string[];
  advisor_in?: string[];
  label_in?: string[];
  created_after?: Date;
  created_before?: Date;
  last_active_after?: Date;
  last_active_before?: Date;
  published?: boolean;
  score_gte?: number;
  score_lt?: number;
  honors?: boolean;
  sort?: AssignmentSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
