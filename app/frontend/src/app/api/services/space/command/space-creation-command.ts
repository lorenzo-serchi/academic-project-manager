/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface SpaceCreationCommand {
  name: string;
  advisorPassword: string;
  candidatePassword: string;
  description?: string;
  discoverable?: boolean;
  locked?: boolean;
}
