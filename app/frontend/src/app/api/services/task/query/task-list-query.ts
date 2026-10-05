/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskSortRule } from './task-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { TaskListOptionalField } from './task-list-optional-field';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { TextSearchHeadlineOptions } from '../../../../types/text-search-headline-options';

export interface TaskListQuery extends ListQuery {
  textSearchQuery?: string;
  hasPendingRequest?: boolean;
  spaceIdIn?: string[];
  creatorUserId?: string;
  titleContains?: string;
  drafted?: boolean;
  assigned?: boolean;
  archived?: boolean;
  published?: boolean;
  labelIdIn?: string[];
  sortRules?: TaskSortRule[];
  fieldsToInclude?: TaskListOptionalField[];
  labelSortRules?: LabelSortRule[];
  labelsLimit?: number;
  statementSummaryCutoff?: number;
  statementHeadlineOptions?: TextSearchHeadlineOptions;
}
