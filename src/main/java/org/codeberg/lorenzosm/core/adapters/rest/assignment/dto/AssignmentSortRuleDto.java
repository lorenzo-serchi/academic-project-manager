/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentSortRule",
    description = "Sorting rule to order assignments by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"progress:desc", "task_title:asc"})
public record AssignmentSortRuleDto(
    @Nonnull AssignmentSortFieldDto sortField, @Nonnull SortDirectionDto sortDirection)
    implements SortRuleDto {
  @Schema(
      name = "AssignmentSortField",
      description =
          """
          Available fields to sort assignment by. Values (case-insensitive):
          \n• progress - Progress of the assignment.
          \n• created_at- Date the assigned was created.
          \n• score - Score of the assignment.
          \n• task_title - Title of the task this is an assignment of.""")
  public enum AssignmentSortFieldDto implements SortFieldDto {
    // TODO: define semantics for unassigned tasks
    PROGRESS,
    ASSIGNED_AT,
    SCORE,
    TASK_TITLE
  }
}
