/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.resourceaction.dto;

import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.resourceaction.dto.ResourceActionSortRuleDto.ResourceActionSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceActionSortRule",
    description = "Sorting rule to order resource actions by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"timestamp:desc"})
public record ResourceActionSortRuleDto(
    @NotNull ResourceActionSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<ResourceActionSortFieldDto> {

  @Schema(
      name = "ResourceActionSortField",
      description =
          """
          Available fields to sort resource actions by. Values (case-insensitive):
          • timestamp - Date at which the action occurred.""")
  public enum ResourceActionSortFieldDto implements SortFieldDto {
    TIMESTAMP
  }
}
