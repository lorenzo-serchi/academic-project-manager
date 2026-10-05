/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AnnouncementFetchOptions } from './announcement-fetch-options';

export interface AnnouncementFetchQuery {
  id: string;
  fetchOptions?: AnnouncementFetchOptions;
}
