/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.inbox.dto;

import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.inbox.dto.InboxEntrySortRuleDto.InboxEntrySortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "InboxEntrySortRule",
    description = "Sorting rule to order inbox entries by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record InboxEntrySortRuleDto(
    @NotNull InboxEntrySortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<InboxEntrySortFieldDto> {

  @Schema(
      name = "InboxEntrySortField",
      description =
          """
          Available fields to sort inbox entries by. Values (case-insensitive):
          • created_at - Creation date of the update.""")
  public enum InboxEntrySortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
