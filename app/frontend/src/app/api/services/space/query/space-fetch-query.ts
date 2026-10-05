/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceFetchOptions } from './space-fetch-options';

export interface SpaceFetchQuery {
  id: string;
  fetchOptions?: SpaceFetchOptions;
}
