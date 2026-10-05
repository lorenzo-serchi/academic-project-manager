/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export type WithRequiredFields<T, K extends keyof T> = Omit<T, K> & Required<Pick<T, K>>;

export type RequiredKeys<T> = Exclude<
  { [K in keyof T]: object extends Pick<T, K> ? never : K }[keyof T],
  undefined
>;

export type OptionalKeys<T> = Exclude<
  { [K in keyof T]: object extends Pick<T, K> ? K : never }[keyof T],
  undefined
>;

export type PrefixKey<K, P extends string> = K extends string ? `${P}${K}` : never;

export type SuffixKey<K, S extends string> = K extends string ? `${K}${S}` : never;

export function mergeDefined<T>(target: T, source: Partial<T>): T {
  return {
    ...target,
    ...Object.fromEntries(Object.entries(source).filter(([_, v]) => v !== undefined)),
  };
}
