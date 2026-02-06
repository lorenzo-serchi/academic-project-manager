/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public sealed interface SortRule<E extends AbstractBaseEntity> {

  default @Nonnull SortRule<E> then(@Nonnull SortRule<E> next) {
    return new ChainedSortRule<>(this, next);
  }

  enum SortDirection {ASC, DESC}

  interface SortField {}

  non-sealed interface SingletonSortRule<E extends AbstractBaseEntity> extends SortRule<E> {

    @Nonnull
    SortField sortField();

    @Nonnull
    SortDirection sortDirection();
  }

  record ChainedSortRule<E extends AbstractBaseEntity>(
      @Nonnull SortRule<E> first,
      @Nonnull SortRule<E> second) implements SortRule<E> {}
}
