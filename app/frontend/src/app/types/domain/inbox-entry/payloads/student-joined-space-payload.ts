/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceRole } from '../../space-member/space-role';
import { User } from '../../user/user';

export interface StudentJoinedSpacePayload {
  role: SpaceRole;
  spaceMemberId: string;
  spaceName: string;
  spaceId: string;
  student: User;
}
