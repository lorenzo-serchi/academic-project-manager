/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from './space-role';
import { SpaceMemberCapabilities } from './space-member-capabiltiies';
import { User } from '../user/user';
import { SpaceMemberStatus } from './space-member-status';

export interface SpaceMember {
  id: string;
  role: SpaceRole;
  joinedAt: Date;
  status: SpaceMemberStatus;
  leftAt: Date | null;
  activeAdvisoriesCount: number | null;
  activeAdvisoriesLimit: number | null;
  user?: User;
  spaceId?: string;
  about?: string;
  capabilities?: SpaceMemberCapabilities;
}
