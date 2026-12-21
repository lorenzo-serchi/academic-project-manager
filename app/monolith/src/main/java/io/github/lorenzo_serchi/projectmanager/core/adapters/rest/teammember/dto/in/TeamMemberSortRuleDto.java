/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberSortRuleDto.TeamMemberSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMemberSortRule",
    description = "Sorting rule to order team members by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"joined_at:desc"})
public record TeamMemberSortRuleDto(
    @NotNull TeamMemberSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<TeamMemberSortFieldDto> {

  @Schema(
      name = "TeamMemberSortField",
      description =
          """
          Available fields to sort team members by. Values (case-insensitive):
          • joined_at - Date the user joined the team.""")
  public enum TeamMemberSortFieldDto implements SortFieldDto {
    JOINED_AT,
  }
}
