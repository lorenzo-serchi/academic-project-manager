/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.TeamSortRuleDto.TeamSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "TeamSortRule",
    description = "Sorting rule to order teams by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"last_active_at:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = TeamSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record TeamSortRuleDto(
    @Nonnull TeamSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "TeamSortField",
      description = """
          Available fields to sort teams by. Values (case-insensitive):
          \n• last_active_at - Date the team was last active.
          \n• created_at - Creation date of the team.""")
  public enum TeamSortFieldDto implements SortFieldDto {
    // TODO: define semantics for unassigned tasks
    LAST_ACTIVE_AT,
    CREATED_AT
  }
}
