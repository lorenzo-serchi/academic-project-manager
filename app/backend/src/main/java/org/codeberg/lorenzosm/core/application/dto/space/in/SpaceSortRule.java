/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public record SpaceSortRule(
    @Nonnull SpaceSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Space> {

  public enum SpaceSortField implements SortField {
    NAME,
    CREATED_AT,
    MEMBERS_COUNT,
  }
}
