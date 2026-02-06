/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../sort-direction';

export interface TaskSortRule {
  sortDirection: SortDirection;
  sortField: TaskSortField;
}

export enum TaskSortField {
  ModifiedAt = 'ModifiedAt',
  Title = 'Title',
}

export function toTaskSortField(field: string): TaskSortField {
  return TaskSortField[field as keyof typeof TaskSortField];
}
