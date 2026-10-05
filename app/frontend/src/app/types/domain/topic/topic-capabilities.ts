/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface TopicCapabilities {
  canPost: Capability;
  canChangeTitle: Capability;
  canChangeBody: Capability;
  canChangeUrgency: Capability;
  canLock: Capability;
  canUnlock: Capability;
  canAddLabels: Capability;
  canRemoveLabels: Capability;
}
