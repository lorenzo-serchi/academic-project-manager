/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface UserCapabilities {
  canChangeSummary: Capability;
  canChangeAbout: Capability;
  canChangeProfilePicture: Capability;
  canChangeContactEmail: Capability;
  canChangeContactPhoneNumber: Capability;
}
