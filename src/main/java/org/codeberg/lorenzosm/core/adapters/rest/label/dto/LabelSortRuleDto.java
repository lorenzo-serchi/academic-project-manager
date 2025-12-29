/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.LabelSortRuleDto.LabelSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "LabelSortRule",
    description = "Sorting rule to order labels by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"name:asc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = LabelSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record LabelSortRuleDto(
    @Nonnull LabelSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "LabelSortField",
      description = """
          Available fields to sort labels by. Values (case-insensitive):
          \n• name - Name of the label.
          \n• created_at - Creation date of the label.""")
  public enum LabelSortFieldDto implements SortFieldDto {
    NAME,
    CREATED_AT,
  }
}