/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamMemberCapabilities } from './team-member-capabilities';
import { User } from '../user/user';

export interface TeamMember {
  id: string;
  user: User;
  leader: boolean;
  publishingConsent: boolean;
  createdAt: Date;
  teamId?: string;
  capabilities?: TeamMemberCapabilities;
}
