/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementSortRuleDto.AnnouncementSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementSortRule",
    description = "Sorting rule to order announcements by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record AnnouncementSortRuleDto(
    @NotNull AnnouncementSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<AnnouncementSortFieldDto> {

  @Schema(
      name = "AnnouncementSortField",
      description =
          """
          Available fields to sort announcements by. Values (case-insensitive):
          • created_at - Creation date of the announcement.""")
  public enum AnnouncementSortFieldDto implements SortFieldDto {
    CREATED_AT
  }
}
