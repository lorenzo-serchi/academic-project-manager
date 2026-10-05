/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export function arraysAreEqual<T, K>(a?: T[], b?: T[], key?: (t: T) => K): boolean {
  if (a === undefined || b === undefined) return false;
  if (a.length !== b.length) return false;
  if (key === undefined) {
    return JSON.stringify(a) === JSON.stringify(b);
  } else {
    return a.every((v, i) => key(v) === key(b[i]));
  }
}

export function arrayInsert<T>(arr: T[], value: T, cmp: (a: T, b: T) => number): number {
  let lo = 0;
  let hi = arr.length;
  while (lo < hi) {
    const mid = Math.floor((lo + hi) / 2);
    if (cmp(value, arr[mid]) <= 0) {
      hi = mid;
    } else {
      lo = mid + 1;
    }
  }
  arr.splice(lo, 0, value);
  return lo;
}

export function longestCommonPrefix(a: string[], b: string[]): string[] {
  const n = Math.min(a.length, b.length);
  let i = 0;
  while (i < n && a[i] === b[i]) i++;
  return a.slice(0, i);
}

export function longestCommonSuffix(a: string[], b: string[]): string[] {
  const n = Math.min(a.length, b.length) * -1;
  let i = -1;
  while (i > n && a[i] === b[i]) i--;
  return a.slice(-1, i);
}
