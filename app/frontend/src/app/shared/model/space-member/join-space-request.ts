/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { JoinSpaceRole } from './join-space-role';

export interface JoinSpaceRequest {
  spaceId: string;
  role: JoinSpaceRole;
  password: string;
  maxAdvisableTasks?: number;
}
