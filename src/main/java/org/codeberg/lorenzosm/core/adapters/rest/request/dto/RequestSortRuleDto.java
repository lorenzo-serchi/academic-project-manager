/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestSortRule",
    description = "Sorting rule to order requests by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record RequestSortRuleDto(
    @Nonnull RequestSortFieldDto sortField, @Nonnull SortDirectionDto sortDirection)
    implements SortRuleDto {

  @Schema(
      name = "RequestSortField",
      description =
          """
          Available fields to sort requests by. Values (case-insensitive):
          \n• created_at - Creation date of the request.""")
  public enum RequestSortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
