/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSortRule } from './label-sort-rule';
import { LabelFetchOptionalField } from './label-fetch-optional-field';

export interface LabelFetchOptions {
  fieldsToInclude?: LabelFetchOptionalField[];
  ancestorsLimit?: number;
  childrenSortRules?: LabelSortRule[];
  childrenLimit?: number;
}
