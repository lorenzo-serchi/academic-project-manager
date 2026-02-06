/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AssignmentSummary } from '../assignment/assignment-summary';
import { LabelSummary } from '../label/label-summary';

export interface TaskSummary {
  id: string;
  title: string;
  statementSummary: string;
  spaceId: string;
  spaceName: string;
  assignment?: AssignmentSummary;
  createdAt: Date;
  drafted: boolean;
  labels: LabelSummary[];
}
