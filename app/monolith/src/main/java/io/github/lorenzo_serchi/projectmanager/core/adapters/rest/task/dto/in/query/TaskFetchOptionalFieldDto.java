/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single task is returned. Values (case-insensitive):
        • creator - Creator of the task (with user information included).
        • assignment - Assignment of the task.
        • space_id - Identifier of the space of the task.
        • space_name - Name of the space of the task.
        • labels - Labels assigned to the task.
        • capabilities - Capabilities the user has on the task.""")
public enum TaskFetchOptionalFieldDto {
  CREATOR,
  ASSIGNMENT,
  SPACE_ID,
  SPACE_NAME,
  LABELS,
  CAPABILITIES
}
