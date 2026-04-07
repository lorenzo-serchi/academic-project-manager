/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface AssignmentSortRule {
  sortDirection: SortDirection;
  sortField: AssignmentSortField;
}

export enum AssignmentSortField {
  Progress = 'Progress',
  AssignedAt = 'AssignedAt',
  LastActiveAt = 'LastActiveAt',
  Score = 'Score',
}
