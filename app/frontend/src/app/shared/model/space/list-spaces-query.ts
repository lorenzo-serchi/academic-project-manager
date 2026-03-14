/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { SpaceSortRule } from './space-sort-rule';

export interface ListSpacesQuery {
  text_search_query?: string;
  created_after?: Date;
  created_before?: Date;
  discoverable?: boolean;
  locked?: boolean;
  member?: boolean;
  name_contains?: string;
  organizer_id_in?: string[];
  sort?: SpaceSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
