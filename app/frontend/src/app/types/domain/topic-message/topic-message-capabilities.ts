/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface TopicMessageCapabilities {
  canChangeText: Capability;
  canDelete: Capability;
  canReply: Capability;
}
