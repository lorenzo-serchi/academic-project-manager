/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TeamSortRule", description = "Represents a sorting rule to order teams by.")
public record TeamSortRuleDto(
    @Nonnull TeamSortFieldDto sortField,
    @Nonnull SortDirectionDto sortDirection
) implements SortRuleDto {

  @Schema(name = "TeamSortField", description = "Available fields to sort a team by.")
  public enum TeamSortFieldDto implements SortFieldDto {
      // TODO: define semantics for unassigned tasks
    @Schema(description = "Sort by the last active date.")
    LAST_ACTIVE_AT,

    @Schema(description = "Sort by the creation date of the team.")
    CREATED_AT
  }
}
