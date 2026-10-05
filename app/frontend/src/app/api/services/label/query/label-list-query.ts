/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSortRule } from './label-sort-rule';
import { LabelListOptionalField } from './label-list-optional-field';
import { ListQuery } from '../../../../types/list-query';

export interface LabelListQuery extends ListQuery {
  idIn?: string[];
  idNotIn?: string[];
  spaceId?: string;
  nameContains?: string;
  name?: string;
  hasParent?: boolean;
  parentLabelId?: string;
  sortRules?: LabelSortRule[];
  fieldsToInclude?: LabelListOptionalField[];
  ancestorsLimit?: number;
  childrenLimit?: number;
}
