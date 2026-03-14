/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UpdateType", description = "Represents the type of update.")
public enum UpdateTypeDto implements ApplicationDto {
  TEAM_VERIFICATION_REQUESTED,
  TASK_ASSIGNMENT_REQUESTED,
  ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
  TEAM_JOIN_REQUESTED,
  REQUEST_DENIED,
  REQUEST_ACCEPTED,
  REQUEST_CANCELLED,
  TEAM_VERIFIED,
  TEAM_ASSIGNED,
  ASSIGNMENT_PROGRESS_REVIEWED,
  STUDENT_JOINED_SPACE,
  ASSIGNMENT_MILESTONE_CREATED,
  TOPIC_CREATED,
  RESOURCE_CREATED;
}
