/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentSortRuleDto.AssignmentSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentSortRule",
    description = "Sorting rule to order assignments by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"progress:desc"})
public record AssignmentSortRuleDto(
    @NotNull AssignmentSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<AssignmentSortFieldDto> {

  @Schema(
      name = "AssignmentSortField",
      description =
          """
          Available fields to sort assignment by. Values (case-insensitive):
          • progress - Progress of the assignment.
          • assigned_at - Creation date of the assignment.
          • last_active_at - Last active date of the assignment.
          • score - Score of the assignment.""")
  public enum AssignmentSortFieldDto implements SortFieldDto {
    PROGRESS,
    ASSIGNED_AT,
    LAST_ACTIVE_AT,
    SCORE
    // TODO [api] [feature] add TASK_TITLE
  }
}
