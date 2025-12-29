/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.UserSortRuleDto.UserSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "UserSortRule",
    description = "Sorting rule to order users by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"last_name:asc", "created_at:desc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = UserSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record UserSortRuleDto(
    @Nonnull UserSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "UserSortField",
      description = """
          Available fields to sort users by. Values (case-insensitive):
          \n• last_name - Last name of the user.
          \n• created_at - Creation date of the user.""")
  public enum UserSortFieldDto implements SortFieldDto {
    LAST_NAME,
    CREATED_AT
  }
}
