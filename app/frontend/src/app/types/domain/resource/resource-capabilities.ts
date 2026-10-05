/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface ResourceCapabilities {
  canComment: Capability;
  canAddChildren: Capability;
  canMove: Capability;
  canArchive: Capability;
  canDelete: Capability;
  canRename: Capability;
  canAddLabels: Capability;
  canRemoveLabels: Capability;
}
