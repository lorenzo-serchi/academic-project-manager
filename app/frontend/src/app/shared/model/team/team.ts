/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamMemberSummary } from './team-member-summary';

export interface Team {
  id: string;
  spaceId: string;
  createdAt: Date;
  lastActiveAt: Date;
  discoverable: boolean;
  members: TeamMemberSummary[];
  membersCount: number;
  verified: boolean;
}
