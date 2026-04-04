/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../../user/user-summary';
import { RequestStatus } from '../../request/request-status';

export interface RequestResolvedPayload {
  requestId: string;
  requester: UserSummary;
  status: RequestStatus;
  spaceId?: string;
  spaceName?: string;
}
