/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { RequestFetchOptionalField } from './request-fetch-optional-field';

export interface RequestFetchOptions {
  fieldsToInclude?: RequestFetchOptionalField[];
}
