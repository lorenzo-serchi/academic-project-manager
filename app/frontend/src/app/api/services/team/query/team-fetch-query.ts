/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamFetchOptions } from './team-fetch-options';

export interface TeamFetchQuery {
  id: string;
  fetchOptions?: TeamFetchOptions;
}
