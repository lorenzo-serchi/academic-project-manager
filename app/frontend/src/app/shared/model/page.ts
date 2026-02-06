/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface Page<T> {
  readonly count: number;
  readonly data: T[];
  readonly nextCursor: string | undefined;
}
