/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;

public enum RequestTypeDto implements ApplicationDto {
  ASSIGNMENT_PROGRESS_REVIEW,
  TEAM_JOIN,
  TASK_ASSIGNMENT,
  TEAM_VERIFICATION
}
