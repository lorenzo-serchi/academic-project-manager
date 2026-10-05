/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMemberFetchOptionalField } from './space-member-fetch-optional-field';

export interface SpaceMemberFetchOptions {
  fieldsToInclude?: SpaceMemberFetchOptionalField[];
}
