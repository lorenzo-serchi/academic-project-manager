/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from '../../../../types/domain/space-member/space-role';
import { SpaceMemberSortRule } from './space-member-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { SpaceMemberListOptionalField } from './space-member-list-optional-field';

export interface SpaceMemberListQuery extends ListQuery {
  fullNameContains?: string;
  spaceRole?: SpaceRole;
  spaceIdIn?: string[];
  availableActiveAdvisoriesCountGte?: number;
  joinedAfterOrAt?: Date;
  joinedBefore?: Date;
  hasLeft?: boolean;
  sort?: SpaceMemberSortRule[];
  fieldsToInclude?: SpaceMemberListOptionalField[];
}
