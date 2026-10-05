/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMemberSortRule } from '../../space-member/query/space-member-sort-rule';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { AssignmentFetchOptionalField } from './assignment-fetch-optional-field';

export interface AssignmentFetchOptions {
  fieldsToInclude?: AssignmentFetchOptionalField[];
  advisorsSortRules?: SpaceMemberSortRule[];
  advisorsLimit?: number;
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
}
