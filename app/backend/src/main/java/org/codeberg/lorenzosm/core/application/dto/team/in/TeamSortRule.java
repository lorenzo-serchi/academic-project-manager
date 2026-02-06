/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.team.Team;

public record TeamSortRule(
    @Nonnull TeamSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Team> {

  public enum TeamSortField implements SortField {
    LAST_ACTIVE,
    CREATED_AT
  }
}
