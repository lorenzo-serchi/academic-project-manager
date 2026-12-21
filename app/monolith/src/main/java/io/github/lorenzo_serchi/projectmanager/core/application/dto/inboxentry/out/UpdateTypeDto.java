/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UpdateType", description = "Represents the type of update.")
public enum UpdateTypeDto implements ApplicationDto {
  ANNOUNCEMENT_CREATED,
  ASSIGNMENT_CREATED,
  ASSIGNMENT_MILESTONE_CREATED,
  ASSIGNMENT_PROGRESS_REVIEWED,
  ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
  REQUEST_ACCEPTED,
  REQUEST_CANCELLED,
  REQUEST_DENIED,
  RESOURCE_CREATED,
  STUDENT_JOINED_SPACE,
  SUCCESSFULLY_JOINED_TEAM,
  TASK_ASSIGNMENT_REQUESTED,
  TEAM_JOIN_REQUESTED,
  TEAM_VERIFICATION_REQUESTED,
  TEAM_VERIFIED,
  TOPIC_CREATED
}
