/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface SpaceCapabilities {
  canJoin?: Capability;
  canRejoin?: Capability;
  canLeave?: Capability;
  canChangeCandidatePassword?: Capability;
  canChangeAdvisorPassword?: Capability;
  canChangeName?: Capability;
  canChangeDescription?: Capability;
  canUnlock?: Capability;
  canLock?: Capability;
  canShow?: Capability;
  canHide?: Capability;
  canCreateLabel?: Capability;
  canCreateDraftedTask?: Capability;
  canCreateNonDraftedTask?: Capability;
  canCreateTeam?: Capability;
  canCreateAnnouncement?: Capability;
}
