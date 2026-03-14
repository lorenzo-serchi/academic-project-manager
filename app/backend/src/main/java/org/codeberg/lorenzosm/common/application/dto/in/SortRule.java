/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public sealed interface SortRule<E extends AbstractBaseEntity> {

  @Nonnull
  SortDirection sortDirection();

  enum SortDirection {
    ASC,
    DESC
  }

  interface SortField {}

  non-sealed interface FieldSortRule<E extends AbstractBaseEntity> extends SortRule<E> {

    @Nonnull
    SortField sortField();
  }

  // FIXME: pointless use of Type Parameter. Only reason this record is here it to support
  // exhaustive
  // switch statements
  record TextSearchRelevanceSortRule<E extends AbstractBaseEntity>(
      @Nonnull String textSearchQuery, @Nonnull SortDirection sortDirection)
      implements SortRule<E> {}
}
