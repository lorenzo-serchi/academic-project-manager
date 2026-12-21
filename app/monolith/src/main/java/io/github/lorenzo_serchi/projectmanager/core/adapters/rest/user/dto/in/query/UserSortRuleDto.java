/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserSortRuleDto.UserSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UserSortRule",
    description = "Sorting rule to order users by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"last_name:asc", "created_at:desc"})
public record UserSortRuleDto(
    @NotNull UserSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<UserSortFieldDto> {

  @Schema(
      name = "UserSortField",
      description =
          """
          Available fields to sort users by. Values (case-insensitive):
          • last_name - Last name of the user.
          • created_at - Creation date of the user.""")
  public enum UserSortFieldDto implements SortFieldDto {
    LAST_NAME,
    CREATED_AT
  }
}
