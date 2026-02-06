/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from '../pagination-direction';
import { LabelSortRule } from './label-sort-rule';
import { LabelField } from './label-field';

export interface ListLabelsQuery {
  id_in?: string[];
  space_id?: string;
  name_contains?: string;
  has_parent?: boolean;
  include?: LabelField[];
  sort?: LabelSortRule[];
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
