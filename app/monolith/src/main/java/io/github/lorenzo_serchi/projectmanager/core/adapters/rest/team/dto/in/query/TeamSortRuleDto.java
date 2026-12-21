/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query.TeamSortRuleDto.TeamSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamSortRule",
    description = "Sorting rule to order teams by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"last_active_at:desc"})
public record TeamSortRuleDto(
    @NotNull TeamSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<TeamSortFieldDto> {

  @Schema(
      name = "TeamSortField",
      description =
          """
          Available fields to sort teams by. Values (case-insensitive):
          • last_active_at - Date the team was last active.
          • created_at - Creation date of the team.
          • members_count - Number of members in the team.""")
  public enum TeamSortFieldDto implements SortFieldDto {
    LAST_ACTIVE_AT, // TODO [api] [documentation] define semantics for unassigned tasks
    CREATED_AT,
    MEMBERS_COUNT
  }
}
