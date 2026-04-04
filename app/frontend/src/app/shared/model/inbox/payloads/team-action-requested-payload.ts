/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserSummary } from '../../user/user-summary';

export interface TeamActionRequestedPayload {
  requestId: string;
  requester: UserSummary;
  spaceName: string;
}
