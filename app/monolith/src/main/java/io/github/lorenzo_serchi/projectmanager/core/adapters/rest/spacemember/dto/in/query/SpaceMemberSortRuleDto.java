/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberSortRuleDto.SpaceMemberSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMemberSortRule",
    description = "Sorting rule to order space members by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"joined_at:desc", "last_name:asc"})
public record SpaceMemberSortRuleDto(
    @NotNull SpaceMemberSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<SpaceMemberSortFieldDto> {

  @Schema(
      name = "SpaceMemberSortField",
      description =
          """
          Available fields to sort space members by. Values (case-insensitive):
          • last_name - Last name of the space member.
          • joined_at - Date the user joined the space.""")
  public enum SpaceMemberSortFieldDto implements SortFieldDto {
    LAST_NAME,
    JOINED_AT,
    // TODO [api] [feature] # tasks worked on, # active tasks
  }
}
