/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TeamStatus } from '../../../../types/domain/team/team-status';

export interface TeamUpdateCommand {
  status?: TeamStatus;
  discoverable?: boolean;
}
