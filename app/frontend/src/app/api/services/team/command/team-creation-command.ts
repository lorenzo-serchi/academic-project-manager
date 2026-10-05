/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TeamCreationCommand {
  spaceId: string;
  discoverable?: boolean;
  creatorPublishingConsent?: boolean;
}
