/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamMember } from '../team-member/team-member';
import { User } from '../user/user';
import { TeamStatus } from './team-status';
import { Page } from '../../page';
import { Assignment } from '../assignment/assignment';
import { TeamCapabilities } from './team-capabilities';

export interface Team {
  id: string;
  leader: User;
  membersCount: number;
  status: TeamStatus;
  verified: boolean;
  verifiedAt: Date | null;
  discoverable: boolean;
  createdAt: Date;
  lastActiveAt: Date;
  publishingConsent?: boolean;
  spaceId?: string;
  spaceName?: string;
  members?: Page<TeamMember>;
  assignment?: Assignment;
  capabilities?: TeamCapabilities;
}
