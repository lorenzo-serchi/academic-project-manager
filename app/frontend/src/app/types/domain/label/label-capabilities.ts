/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface LabelCapabilities {
  canChangeName: Capability;
  canChangeDescription: Capability;
  canChangeColor: Capability;
  canAddChildren: Capability;
  canDelete: Capability;
}
