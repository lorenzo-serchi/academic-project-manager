/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../../types/sort-direction';

export interface TaskSortRule {
  sortField: TaskSortField;
  sortDirection: SortDirection;
}

export enum TaskSortField {
  ModifiedAt = 'last modified',
  Title = 'title',
  PendingRequests = 'pending requests',
}

export function toTaskSortField(field: string): TaskSortField {
  return TaskSortField[field as keyof typeof TaskSortField];
}
