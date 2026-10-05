/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskFetchOptionalField } from './task-fetch-optional-field';
import { LabelSortRule } from '../../label/query/label-sort-rule';

export interface TaskFetchOptions {
  fieldsToInclude?: TaskFetchOptionalField[];
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
}
