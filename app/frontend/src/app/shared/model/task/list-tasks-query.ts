/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { TaskSortRule } from './task-sort-rule';

export interface ListTasksQuery {
  text_search_query?: string;
  archived?: boolean;
  assigned?: boolean;
  drafted?: boolean;
  label_id_in?: string[];
  published?: boolean;
  space_id_in?: string[];
  title_contains?: string;
  sort?: TaskSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
