/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskFetchOptions } from './task-fetch-options';

export interface TaskFetchQuery {
  id: string;
  fetchOptions?: TaskFetchOptions;
}
