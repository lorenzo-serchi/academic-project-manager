/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserFetchOptionalField } from './user-fetch-optional-field';

export interface UserFetchOptions {
  fieldsToInclude?: UserFetchOptionalField[];
}
