/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceCommentFetchOptionalField } from './resource-comment-fetch-optional-field';

export interface ResourceCommentFetchOptions {
  fieldsToInclude?: ResourceCommentFetchOptionalField[];
}
