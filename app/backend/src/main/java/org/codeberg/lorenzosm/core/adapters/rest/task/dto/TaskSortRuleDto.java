/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskSortRule",
    description = "Sorting rule to order tasks by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"title:asc"})
public record TaskSortRuleDto(
  @Nonnull TaskSortFieldDto sortField,
  @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {
    @Schema(
        name = "TaskSortField",
        description = """
          Available fields to sort tasks by. Values (case-insensitive):
          \n• modified_at - Last modification date of the task.
          \n• assigned_at - Date the task was assigned.
          \n• title - Title of the task.""")
    public enum TaskSortFieldDto implements SortFieldDto {
      MODIFIED_AT,
      TITLE
    }
}