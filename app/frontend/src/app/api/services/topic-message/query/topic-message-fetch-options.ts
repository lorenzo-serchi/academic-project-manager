/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicMessageFetchOptionalField } from './topic-message-fetch-optional-field';

export interface TopicMessageFetchOptions {
  fieldsToInclude?: TopicMessageFetchOptionalField[];
}
