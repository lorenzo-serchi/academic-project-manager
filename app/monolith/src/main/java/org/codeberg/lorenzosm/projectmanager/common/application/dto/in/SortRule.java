/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.application.dto.in;

import jakarta.annotation.Nonnull;

public sealed interface SortRule {

  @Nonnull
  SortDirection sortDirection();

  interface SortField {}

  non-sealed interface FieldSortRule extends SortRule {
    @Nonnull
    SortField sortField();
  }

  enum SortDirection {
    ASC,
    DESC
  }

  record TextSearchRelevanceSortRule(
      @Nonnull String textSearchQuery, @Nonnull SortDirection sortDirection) implements SortRule {}
}
