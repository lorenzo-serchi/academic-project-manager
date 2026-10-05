/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TeamJoinRequestCreationCommand {
  teamId: string;
  message: string;
  publishingConsent: boolean;
}
