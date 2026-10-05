/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Capability } from '../../capability';

export interface AssignmentCapabilities {
  canCreateProgressReview: Capability;
  canCreateTopic: Capability;
  canChangeProgress: Capability;
  canChangeScore: Capability;
  canPublish: Capability;
  canUnpublish: Capability;
  canAddAdvisors: Capability;
  canRemoveAdvisors: Capability;
  canDelete: Capability;
}
