/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentListOptionalField",
    description =
        """
        Optional fields of each assignment to request the inclusion of when a list is returned. Values (case-insensitive):
        • space_id - Identifier of the space of the assignment.
        • space_name - Name of the space of the assignment.
        • task - Task that this is an assignment of.
        • team - Assigned team.
        • advisors - Advisors advising the assignment (with user information included).
        • labels - Labels assigned to the task of the assignment.""")
public enum AssignmentListOptionalFieldDto {
  SPACE_ID,
  SPACE_NAME,
  TASK,
  TEAM,
  ADVISORS,
  LABELS,
}
