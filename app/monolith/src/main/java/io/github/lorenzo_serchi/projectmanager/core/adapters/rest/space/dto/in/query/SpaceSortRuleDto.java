/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceSortRuleDto.SpaceSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceSortRule",
    description = "Sorting rule to order spaces by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"members_count:desc"})
public record SpaceSortRuleDto(
    @NotNull SpaceSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<SpaceSortFieldDto> {

  @Schema(
      name = "SpaceSortField",
      description =
          """
          Available fields to sort spaces by. Values (case-insensitive):
          • name - Name of the space.
          • created_at - Creation date of the space.
          • members_count - Number of members of the space.""")
  public enum SpaceSortFieldDto implements SortFieldDto {
    NAME,
    CREATED_AT,
    MEMBERS_COUNT,
  }
}
