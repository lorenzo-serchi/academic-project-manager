/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface AssignmentSortRule {
  sortField: AssignmentSortField;
  sortDirection: SortDirection;
}

export enum AssignmentSortField {
  Progress = 'Progress',
  AssignedAt = 'AssignedAt',
  LastActiveAt = 'LastActiveAt',
  Score = 'Score',
}
