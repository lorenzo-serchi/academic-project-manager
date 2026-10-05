/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { PaginationDirection } from './pagination-direction';

export interface ListQuery {
  limit?: number;
  cursor?: string;
  direction?: PaginationDirection;
}
