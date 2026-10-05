/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamFetchOptionalField } from './team-fetch-optional-field';
import { TeamMemberSortRule } from '../../team-member/query/team-member-sort-rule';

export interface TeamFetchOptions {
  fieldsToInclude?: TeamFetchOptionalField[];
  teamMembersSortRules?: TeamMemberSortRule[];
  teamMembersLimit?: number;
}
