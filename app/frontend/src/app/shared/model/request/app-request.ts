/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../user/user-summary';
import { RequestStatus } from './request-status';

export interface AppRequest {
  id: string;
  type?: string;
  message: string;
  requester: UserSummary;
  spaceId: string;
  status: RequestStatus;
  createdAt: Date;
}
