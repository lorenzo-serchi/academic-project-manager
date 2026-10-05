/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { RequestStatus } from './request-status';
import { RequestType } from './request-type';
import { TaskAssignmentRequest } from './task-assignment-request';
import { RequestCapabilities } from './request-capabilities';
import { User } from '../user/user';

export type Request = BaseRequest | (BaseRequest & TaskAssignmentRequest);

interface BaseRequest {
  id: string;
  type: RequestType;
  message: string;
  requester: User;
  spaceId: string;
  status: RequestStatus;
  createdAt: Date;
  capabilities?: RequestCapabilities;
}
