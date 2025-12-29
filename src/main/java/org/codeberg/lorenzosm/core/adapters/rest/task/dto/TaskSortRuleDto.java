/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.TaskSortRuleDto.TaskSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "TaskSortRule",
    description = "Sorting rule to order tasks by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"progress:desc", "title:asc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = TaskSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record TaskSortRuleDto(
  @Nonnull TaskSortFieldDto sortField,
  @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {
    @Schema(
        name = "TaskSortField",
        description = """
          Available fields to sort tasks by. Values (case-insensitive):
          \n• progress - Progress of the task.
          \n• modified_at - Last modification date of the task.
          \n• assigned_at - Date the task was assigned.
          \n• title - Title of the task.""")
    public enum TaskSortFieldDto implements SortFieldDto {
      // TODO: define semantics for unassigned tasks
      PROGRESS,
      MODIFIED_AT,
      ASSIGNED_AT,
      TITLE
    }
}