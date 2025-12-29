/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.SpaceSortRuleDto.SpaceSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "SpaceSortRule",
    description = "Sorting rule to order spaces by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"members_count:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = SpaceSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record SpaceSortRuleDto(
    @Nonnull SpaceSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "SpaceSortField",
      description = """
          Available fields to sort spaces by. Values (case-insensitive):
          \n• name - Name of the space.
          \n• created_at - Creation date of the space.
          \n• members_count - Number of members of the space.""")
  public enum SpaceSortFieldDto implements SortFieldDto {
    NAME,
    CREATED_AT,
    MEMBERS_COUNT,
  }
}