/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskSortRuleDto.TaskSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskSortRule",
    description = "Sorting rule to order tasks by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"title:asc"})
public record TaskSortRuleDto(
    @NotNull TaskSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<TaskSortFieldDto> {

  @Schema(
      name = "TaskSortField",
      description =
          """
          Available fields to sort tasks by. Values (case-insensitive):
          • modified_at - Last modification date of the task.
          • title - Title of the task.
          • pending_requests - Number of pending assignment requests made by teams.""")
  public enum TaskSortFieldDto implements SortFieldDto {
    MODIFIED_AT,
    TITLE,
    PENDING_REQUESTS
  }
}
