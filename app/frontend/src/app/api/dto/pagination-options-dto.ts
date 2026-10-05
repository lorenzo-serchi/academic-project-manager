/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { CursorDirectionDto } from '../generated/models/cursor-direction-dto';

export interface PaginationOptionsDto {
  limit?: number;
  cursor?: string;
  direction?: CursorDirectionDto;
}
