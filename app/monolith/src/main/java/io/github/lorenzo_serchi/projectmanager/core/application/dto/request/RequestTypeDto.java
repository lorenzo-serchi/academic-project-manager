/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "RequestType", description = "The type of request.")
public enum RequestTypeDto implements ApplicationDto {
  ASSIGNMENT_PROGRESS_REVIEW,
  TEAM_JOIN,
  TASK_ASSIGNMENT,
  TEAM_VERIFICATION;

  public static final String ASSIGNMENT_PROGRESS_REVIEW_KEY = "assignment_progress_review";
  public static final String TEAM_JOIN_KEY = "team_join";
  public static final String TASK_ASSIGNMENT_KEY = "task_assignment";
  public static final String TEAM_VERIFICATION_KEY = "team_verification";
}
