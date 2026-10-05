/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { User } from '../../user/user';

export interface TeamActionRequestedPayload {
  requestId: string;
  teamId: string;
  requester: User;
  spaceId: string;
  spaceName: string;
}
