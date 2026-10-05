/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { InboxFetchOptionalField } from './inbox-fetch-optional-field';

export interface InboxFetchOptions {
  fieldsToInclude?: InboxFetchOptionalField[];
}
