/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../user/user-summary';

export interface Space {
  readonly id: string;
  readonly name: string;
  readonly description: string;
  readonly discoverable: boolean;
  readonly locked: boolean;
  readonly createdAt: Date;
  readonly organizer: UserSummary;
  readonly membersCount?: number;
}
