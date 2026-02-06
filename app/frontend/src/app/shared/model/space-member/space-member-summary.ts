/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from './space-role';
import { UserSummary } from '../user/user-summary';

export interface SpaceMemberSummary {
  readonly id: string;
  readonly role: SpaceRole;
  readonly user?: UserSummary;
}
