/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceSortRule } from './resource-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { LabelSortRule } from '../../label/query/label-sort-rule';
import { ResourceListOptionalField } from './resource-list-optional-field';

export interface ResourceListQuery extends ListQuery {
  textSearchQuery?: string;
  idIn?: string[];
  assignmentIdIn?: string[];
  mediaType?: string;
  nameContains?: string;
  name?: string;
  path?: string[];
  fullPath?: string[];
  parentFolderId?: string;
  rootOnly?: boolean;
  published?: boolean;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  creatorUserId?: string;
  scoreGreaterThanOrEqualTo?: number;
  scoreLessThan?: number;
  labelIn?: string[];
  fieldsToInclude?: ResourceListOptionalField[];
  labelsSortRules?: LabelSortRule[];
  labelsLimit?: number;
  ancestorsLimit?: number;
  childrenLimit?: number;
  sortRules?: ResourceSortRule[];
}
