/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceSortRuleDto.ResourceSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceSortRule",
    description = "Sorting rule to order resources by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc", "size:desc"})
public record ResourceSortRuleDto(
    @NotNull ResourceSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<ResourceSortFieldDto> {

  @Schema(
      name = "ResourceSortField",
      description =
          """
          Available fields to sort resources by. Values (case-insensitive):
          • depth - Number of ancestors of the resource.
          • name - Name of the resource.
          • size - Size of the resource.
          • created_at - Creation date of the resource.""")
  public enum ResourceSortFieldDto implements SortFieldDto {
    DEPTH,
    NAME,
    SIZE,
    CREATED_AT
  }
}
