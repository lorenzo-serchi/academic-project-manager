/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AssignmentSortRule } from './assignment-sort-rule';
import { AssignmentListOptionalField } from './assignment-list-optional-field';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { SpaceMemberSortRule } from '../../space-member/query/space-member-sort-rule';
import { ListQuery } from '../../../../types/list-query';

export interface AssignmentListQuery extends ListQuery {
  spaceIdIn?: string[];
  advisorUserIdIn?: string[];
  active?: boolean;
  published?: boolean;
  createdAfter?: Date;
  createdBefore?: Date;
  lastActiveAfter?: Date;
  lastActiveBefore?: Date;
  scoreGte?: number;
  scoreLt?: number;
  honors?: boolean;
  labelIdIn?: string[];
  sortRules?: AssignmentSortRule[];
  labelSortRules?: LabelSortRule[];
  labelsLimit?: number;
  advisorsSortRules?: SpaceMemberSortRule[];
  advisorsLimit?: number;
  fieldsToInclude?: AssignmentListOptionalField[];
}
