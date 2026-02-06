/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../user/user-summary';

export interface TeamMemberSummary {
  user: UserSummary;
  leader: boolean;
  publishingConsent: boolean;
  joinedAt: Date;
}
