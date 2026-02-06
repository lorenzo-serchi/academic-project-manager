/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from './space-role';
import { UserSummary } from '../user/user-summary';

export interface SpaceMember {
  id: string;
  spaceId: string;
  role: SpaceRole;
  activelyAdvisedTasksCount?: number;
  joinedAt: Date;
  maxAdvisableTasks?: number;
  user: UserSummary;
}
