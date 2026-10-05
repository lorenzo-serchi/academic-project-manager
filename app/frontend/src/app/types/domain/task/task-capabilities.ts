/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface TaskCapabilities {
  canChangeTitle: Capability;
  canChangeStatement: Capability;
  canDraft: Capability;
  canUnDraft: Capability;
  canRequest: Capability;
  canAddLabels: Capability;
  canRemoveLabels: Capability;
  canDelete: Capability;
  canAssign: Capability;
}
