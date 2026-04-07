/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMemberSummary } from '../space-member/space-member-summary';
import { Team } from '../team/team';
import { AssignmentScore } from './assignment-score';

export interface Assignment {
  id: string;
  team: Team;
  advisors: SpaceMemberSummary[];
  taskId: string;
  taskTitle: string;
  createdAt: string;
  lastActiveAt: string;
  progress: number;
  score?: AssignmentScore;
  endedAt?: string;
  published: boolean;
}
