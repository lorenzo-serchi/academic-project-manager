/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { UpdateSortRule } from './update-sort-rule';

export interface ListUpdatesQuery {
  type?: string;
  seen?: boolean;
  created_after?: Date;
  created_before?: Date;
  sort?: UpdateSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
