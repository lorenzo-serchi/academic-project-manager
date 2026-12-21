/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqSortRuleDto.FaqSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "FaqSortRule",
    description = "Sorting rule to order FAQs by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record FaqSortRuleDto(
    @NotNull FaqSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<FaqSortFieldDto> {

  @Schema(
      name = "FaqSortField",
      description =
          """
          Available fields to sort FAQs by. Values (case-insensitive):
          • question - Question of the FAQ.
          • created_at - Creation date of the FAQ.""")
  public enum FaqSortFieldDto implements SortFieldDto {
    QUESTION,
    CREATED_AT,
  }
}
