/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestSortRuleDto.RequestSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestSortRule",
    description = "Sorting rule to order requests by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record RequestSortRuleDto(
    @NotNull RequestSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<RequestSortFieldDto> {

  @Schema(
      name = "RequestSortField",
      description =
          """
          Available fields to sort requests by. Values (case-insensitive):
          • created_at - Creation date of the request.""")
  public enum RequestSortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
