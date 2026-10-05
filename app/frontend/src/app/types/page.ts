/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface Page<T> {
  count: number;
  items: T[];
  nextCursor?: string;
}

export function pageOf<T>(item: T): Page<T> {
  return {
    count: 1,
    items: [item],
    nextCursor: undefined,
  };
}

export function emptyPage() {
  return {
    count: 0,
    items: [],
    nextCursor: undefined,
  };
}
