/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSummary } from '../label/label-summary';
import { SpaceMemberSummary } from '../space-member/space-member-summary';
import { AssignmentScore } from '../assignment/assignment-score';

export interface ResourceSummary {
  id: string;
  path: string;
  name: string;
  folder: boolean;
  size: number;
  mediaType?: string;
  assignmentId: string;
  assignmentScore?: AssignmentScore;
  taskTitle: string;
  labels: LabelSummary[];
  creator: SpaceMemberSummary;
  createdAt: Date;
}
