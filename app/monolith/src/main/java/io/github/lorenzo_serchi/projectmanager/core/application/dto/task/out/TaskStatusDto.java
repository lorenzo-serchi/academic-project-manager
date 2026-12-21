/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TaskStatus", description = "Status of a task.")
public enum TaskStatusDto {
  DRAFTED,
  UNASSIGNED,
  ASSIGNED
}
