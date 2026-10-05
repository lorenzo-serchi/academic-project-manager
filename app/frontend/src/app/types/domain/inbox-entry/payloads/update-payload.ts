/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskActionRequestedPayload } from './task-action-requested-payload';
import { AssignmentProgressReviewedPayload } from './assignment-progress-reviewed-payload';
import { RequestResolvedPayload } from './request-resolved-payload';
import { TeamPayload } from './team-payload';
import { StudentJoinedSpacePayload } from './student-joined-space-payload';
import { TeamActionRequestedPayload } from './team-action-requested-payload';
import { AssignmentCreatedPayload } from './assignment-created-payload';
import { AnnouncementCreatedPayload } from './announcement-created-payload';

export type UpdatePayload =
  | AnnouncementCreatedPayload
  | AssignmentCreatedPayload
  | AssignmentProgressReviewedPayload
  | RequestResolvedPayload
  | TeamPayload
  | StudentJoinedSpacePayload
  | TaskActionRequestedPayload
  | TeamActionRequestedPayload;
