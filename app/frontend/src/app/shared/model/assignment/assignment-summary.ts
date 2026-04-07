/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamSummary } from '../team/team-summary';
import { LabelSummary } from '../label/label-summary';

export interface AssignmentSummary {
  id: string;
  taskTitle: string;
  team: TeamSummary;
  progress: number;
  published: boolean;
  scoreValue?: number;
  scoreHonors?: boolean;
  lastActiveAt: Date;
  labels: LabelSummary[];
}
