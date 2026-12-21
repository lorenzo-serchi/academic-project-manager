/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto.LabelSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelSortRule",
    description = "Sorting rule to order labels by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"name:asc"})
public record LabelSortRuleDto(
    @NotNull LabelSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<LabelSortFieldDto> {

  @Schema(
      name = "LabelSortField",
      description =
          """
          Available fields to sort labels by. Values (case-insensitive):
          • depth - Number of ancestors of the label.
          • name - Name of the label.
          • created_at - Creation date of the label.""")
  public enum LabelSortFieldDto implements SortFieldDto {
    DEPTH,
    NAME,
    CREATED_AT,
  }
}
