/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicFetchOptions } from './topic-fetch-options';

export interface TopicFetchQuery {
  id: string;
  fetchOptions?: TopicFetchOptions;
}
