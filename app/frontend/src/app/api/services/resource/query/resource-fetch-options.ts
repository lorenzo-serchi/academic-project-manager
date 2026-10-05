/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceFetchOptionalField } from './resource-fetch-optional-field';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { ResourceSortRule } from './resource-sort-rule';

export interface ResourceFetchOptions {
  fieldsToInclude?: ResourceFetchOptionalField[];
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
  ancestorsLimit?: number;
  childrenSortRules?: ResourceSortRule[];
  childrenLimit?: number;
}
