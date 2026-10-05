/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface FaqCapabilities {
  canAddLabels: Capability;
  canChangeAnswer: Capability;
  canChangeQuestion: Capability;
  canDelete: Capability;
  canDraft: Capability;
  canRemoveLabels: Capability;
  canUnDraft: Capability;
}
