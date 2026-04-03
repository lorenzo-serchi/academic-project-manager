/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestType",
    description = "The type of request.",
    enumeration = {
      "assignment_progress_review",
      "team_join",
      "task_assignment",
      "team_verification"
    })
public enum RequestTypeDto implements ApplicationDto {
  ASSIGNMENT_PROGRESS_REVIEW,
  TEAM_JOIN,
  TASK_ASSIGNMENT,
  TEAM_VERIFICATION
}
