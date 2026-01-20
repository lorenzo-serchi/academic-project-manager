/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.ResourceSortRuleDto.ResourceSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "ResourceSortRule",
    description = "Sorting rule to order resources by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc", "size:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = ResourceSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record ResourceSortRuleDto(
    @Nonnull ResourceSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "ResourceSortField",
      description = """
          Available fields to sort resources by. Values (case-insensitive):
          \n• name - Name of the resource.
          \n• size - Size of the resource.
          \n• created_at - Creation date of the resource.""")
  public enum ResourceSortFieldDto implements SortFieldDto {
    NAME,
    SIZE,
    CREATED_AT
  }
}