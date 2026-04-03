/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UpdateType",
    description = "Represents the type of update.",
    enumeration = {
      "team_verification_requested",
      "task_assignment_requested",
      "assignment_progress_review_requested",
      "team_join_requested",
      "request_denied",
      "request_accepted",
      "request_cancelled",
      "team_verified",
      "assignment_created",
      "assignment_progress_reviewed",
      "student_joined_space",
      "assignment_milestone_created",
      "topic_created",
      "resource_created"
    })
public enum UpdateTypeDto implements ApplicationDto {
  TEAM_VERIFICATION_REQUESTED,
  TASK_ASSIGNMENT_REQUESTED,
  ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
  TEAM_JOIN_REQUESTED,
  REQUEST_DENIED,
  REQUEST_ACCEPTED,
  REQUEST_CANCELLED,
  TEAM_VERIFIED,
  ASSIGNMENT_CREATED,
  ASSIGNMENT_PROGRESS_REVIEWED,
  STUDENT_JOINED_SPACE,
  ASSIGNMENT_MILESTONE_CREATED,
  TOPIC_CREATED,
  RESOURCE_CREATED;
}
