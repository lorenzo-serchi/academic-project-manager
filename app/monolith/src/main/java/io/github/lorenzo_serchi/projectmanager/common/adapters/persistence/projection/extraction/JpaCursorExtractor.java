/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Tuple;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

@FunctionalInterface
public interface JpaCursorExtractor<C extends BaseCursor<?>> {

  @Nonnull
  C extractCursor(
      @Nonnull JpaAbstractBaseProjection projection,
      @Nonnull JpaSortRules sortRules,
      @Nonnull Tuple tuple);
}
