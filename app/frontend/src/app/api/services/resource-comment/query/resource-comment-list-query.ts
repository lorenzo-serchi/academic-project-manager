/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ListQuery } from '../../../../types/list-query';
import { ResourceCommentSortRule } from './resource-comment-sort-rule';

export interface ResourceCommentListQuery extends ListQuery {
  resourceId?: string;
  sortRules?: ResourceCommentSortRule[];
}
