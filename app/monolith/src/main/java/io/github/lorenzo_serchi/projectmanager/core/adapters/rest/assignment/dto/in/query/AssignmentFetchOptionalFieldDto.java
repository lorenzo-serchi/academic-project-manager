/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single assignment is returned. Values (case-insensitive):
        • space_id - Identifier of the space of the assignment.
        • space_name - Name of the space of the assignment.
        • team - Assigned team.
        • advisors - Advisors advising the assignment.
        • task - Task that this is an assignment of.
        • labels - Labels assigned to the associated task.
        • capabilities - Capabilities the user has on the assignment.""")
public enum AssignmentFetchOptionalFieldDto {
  SPACE_ID,
  SPACE_NAME,
  TEAM,
  ADVISORS,
  TASK,
  LABELS,
  CAPABILITIES
}
