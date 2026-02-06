/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../user/user-summary';

export interface TeamSummary {
  id: string;
  createdAt: Date;
  lastActiveAt: Date;
  discoverable: boolean;
  leader?: UserSummary;
  membersCount: number;
  verified: boolean;
}
