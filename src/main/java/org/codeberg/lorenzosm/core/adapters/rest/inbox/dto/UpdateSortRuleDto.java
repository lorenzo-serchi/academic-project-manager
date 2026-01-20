/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.LabelSortRuleDto.LabelSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "UpdateSortRule",
    description = "Sorting rule to order updates by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = LabelSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record UpdateSortRuleDto(
    @Nonnull UpdateSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "UpdateSortField",
      description = """
          Available fields to sort updates by. Values (case-insensitive):
          \n• created_at - Creation date of the update.""")
  public enum UpdateSortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
