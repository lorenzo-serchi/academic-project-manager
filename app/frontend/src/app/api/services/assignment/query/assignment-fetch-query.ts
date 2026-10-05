/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AssignmentFetchOptions } from './assignment-fetch-options';

export interface AssignmentFetchQuery {
  id: string;
  fetchOptions?: AssignmentFetchOptions;
}
