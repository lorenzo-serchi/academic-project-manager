/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserFetchOptions } from './user-fetch-options';

export interface UserFetchQuery {
  id: string;
  fetchOptions?: UserFetchOptions;
}
