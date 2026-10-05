/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface SpaceMemberCapabilities {
  canChangeAbout?: Capability;
  canChangeActiveAdvisoriesLimit?: Capability;
  canAdvise?: Capability;
}
