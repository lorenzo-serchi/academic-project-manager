/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceJoinRole } from './space-join-role';

export interface SpaceMemberCreationCommand {
  spaceId: string;
  role: SpaceJoinRole;
  password: string;
  activeAdvisoriesLimit?: number;
}
