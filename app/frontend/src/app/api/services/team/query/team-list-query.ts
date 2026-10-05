/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamSortRule } from './team-sort-rule';
import { ListQuery } from '../../../../types/list-query';
import { TeamListOptionalField } from './team-list-optional-field';
import { TeamMemberSortRule } from '../../team-member/query/team-member-sort-rule';

export interface TeamListQuery extends ListQuery {
  spaceIdIn?: string[];
  memberFullNameContains?: string;
  createdAfterOrAt?: Date;
  createdBefore?: Date;
  userIsMember?: boolean;
  userIsLeader?: boolean;
  verified?: boolean;
  sortRules?: TeamSortRule[];
  fieldsToInclude?: TeamListOptionalField[];
  teamMembersSortRules?: TeamMemberSortRule[];
  teamMembersLimit?: number;
}
