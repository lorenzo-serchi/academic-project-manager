/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { RequestStatus } from '../../request/request-status';
import { User } from '../../user/user';

export interface RequestResolvedPayload {
  requestId: string;
  requester: User;
  status: RequestStatus;
  spaceId: string;
  spaceName: string;
}
