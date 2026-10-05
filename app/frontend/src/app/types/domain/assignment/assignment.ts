/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { AssignmentScore } from './assignment-score';
import { Team } from '../team/team';
import { AssignmentStatus } from './assignment-status';
import { Page } from '../../page';
import { Label } from '../label/label';
import { AssignmentCapabilities } from './assignment-capabilities';
import { Task } from '../task/task';
import { SpaceMember } from '../space-member/space-member';

export interface Assignment {
  id: string;
  progress: number;
  endedAt: Date | null;
  score: AssignmentScore | null;
  status: AssignmentStatus;
  lastActiveAt: Date;
  createdAt: Date;
  spaceId?: string;
  spaceName?: string;
  team?: Team;
  advisors?: Page<SpaceMember>;
  task?: Task;
  labels?: Page<Label>;
  capabilities?: AssignmentCapabilities;
}
