/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { User } from '../../user/user';

export interface TaskActionRequestedPayload {
  requestId: string;
  requester: User;
  spaceName: string;
  spaceId: string;
  taskTitle: string;
  taskId: string;
}
