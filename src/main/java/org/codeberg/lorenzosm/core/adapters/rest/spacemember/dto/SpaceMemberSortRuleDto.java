/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.SpaceMemberSortRuleDto.SpaceMemberSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.media.SchemaProperty;

@Schema(
    name = "SpaceMemberSortRule",
    description = "Sorting rule to order space members by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"joined_at:desc", "last_name:asc"},
    properties = {
        @SchemaProperty(name = "sort_field", implementation = SpaceMemberSortFieldDto.class),
        @SchemaProperty(name = "sort_direction", implementation = SortDirectionDto.class)})
public record SpaceMemberSortRuleDto(
    @Nonnull SpaceMemberSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "SpaceMemberSortField",
      description = """
          Available fields to sort space members by. Values (case-insensitive):
          \n• last_name - Last name of the space member.
          \n• joined_at - Date the user joined the space.""")
  public enum SpaceMemberSortFieldDto implements SortFieldDto {
    LAST_NAME,
    JOINED_AT,
    // TODO: # tasks worked on, # active tasks
  }
}