/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentStatus", description = "Status of an assignment.")
public enum AssignmentStatusDto implements ApplicationDto {
  ACTIVE,
  ARCHIVED,
  PUBLISHED
}
