/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementSortRule",
    description = "Sorting rule to order announcements by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record AnnouncementSortRuleDto (
  @Nonnull AnnouncementSortFieldDto sortField,
  @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(
      name = "AnnouncementSortField",
      description = """
          Available fields to sort announcements by. Values (case-insensitive):
          \n• created_at - Creation date of the announcement.""")
  public enum AnnouncementSortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
