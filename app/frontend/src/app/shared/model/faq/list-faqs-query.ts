/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { FaqSortRule } from './FaqSortRule';

export interface ListFaqsQuery {
  space_id?: string;
  drafted?: boolean;
  sort?: FaqSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
