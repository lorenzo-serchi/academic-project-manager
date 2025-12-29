/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.FaqSortRuleDto.FaqSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "FaqSortRule",
    description = "Sorting rule to order FAQs by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = FaqSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record FaqSortRuleDto(
    @Nonnull FaqSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "FaqSortField",
      description = """
          Available fields to sort FAQs by. Values (case-insensitive):
          \n• question - Question of the FAQ.
          \n• created_at - Creation date of the FAQ.""")
  public enum FaqSortFieldDto implements SortFieldDto {
    QUESTION,
    CREATED_AT,
  }
}
