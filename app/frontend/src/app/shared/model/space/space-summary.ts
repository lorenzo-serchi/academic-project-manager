/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../user/user-summary';

export interface SpaceSummary {
  id: string;
  name: string;
  descriptionSummary?: string;
  discoverable: boolean;
  locked: boolean;
  createdAt: Date;
  organizer: UserSummary;
  membersCount?: number;
}
