/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceFetchOptions } from './resource-fetch-options';

export interface ResourceFetchQuery {
  id: string;
  fetchOptions?: ResourceFetchOptions;
}
