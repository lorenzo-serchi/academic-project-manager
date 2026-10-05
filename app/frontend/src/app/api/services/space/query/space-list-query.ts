/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceSortRule } from './space-sort-rule';
import { TextSearchHeadlineOptions } from '../../../../types/text-search-headline-options';
import { ListQuery } from '../../../../types/list-query';
import { SpaceListOptionalField } from './space-optional-field';

export interface SpaceListQuery extends ListQuery {
  textSearchQuery?: string;
  nameContains?: string;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  organizerUserIdIn?: string[];
  userIsMember?: boolean;
  locked?: boolean;
  discoverable?: boolean;
  sortRules?: SpaceSortRule[];
  fieldsToInclude?: SpaceListOptionalField[];
  descriptionSummaryCutoff?: number;
  descriptionHeadlineOptions?: TextSearchHeadlineOptions;
}
