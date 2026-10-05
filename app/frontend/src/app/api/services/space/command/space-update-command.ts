/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface SpaceUpdateCommand {
  name?: string;
  description?: string;
  discoverable?: boolean;
  locked?: boolean;
  candidatePassword?: string;
  advisorPassword?: string;
  allowTaskProposals?: boolean;
  teamMembershipsLimit?: number;
}
