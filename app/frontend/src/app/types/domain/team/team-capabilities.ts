/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface TeamCapabilities {
  canJoin: Capability;
  canLeave: Capability;
  canShow: Capability;
  canHide: Capability;
  canVerify: Capability;
  canRequestVerification: Capability;
  canAssign: Capability;
  canDelete: Capability;
}
