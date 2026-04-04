/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskActionRequestedPayload } from './task-action-requested-payload';
import { AssignmentProgressReviewedPayload } from './assignment-progress-reviewed-payload';
import { RequestResolvedPayload } from './request-resolved-payload';
import { TeamStatusPayload } from './team-status-payload';
import { StudentJoinedSpacePayload } from './student-joined-space-payload';
import { TeamActionRequestedPayload } from './team-action-requested-payload';
import { AssignmentCreatedPayload } from './assignment-created-payload';

export type UpdatePayload =
  | AssignmentCreatedPayload
  | AssignmentProgressReviewedPayload
  | RequestResolvedPayload
  | TeamStatusPayload
  | StudentJoinedSpacePayload
  | TaskActionRequestedPayload
  | TeamActionRequestedPayload;
