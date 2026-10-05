/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AnnouncementFetchOptionalField } from './announcement-fetch-optional-field';

export interface AnnouncementFetchOptions {
  fieldsToInclude?: AnnouncementFetchOptionalField[];
}
