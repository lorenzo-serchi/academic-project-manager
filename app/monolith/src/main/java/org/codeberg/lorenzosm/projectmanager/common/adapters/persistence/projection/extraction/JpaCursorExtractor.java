/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Tuple;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import org.codeberg.lorenzosm.projectmanager.common.application.util.BaseCursor;

@FunctionalInterface
public interface JpaCursorExtractor<C extends BaseCursor<?>> {

  @Nonnull
  C extractCursor(
      @Nonnull JpaAbstractBaseProjection projection,
      @Nonnull JpaSortRules sortRules,
      @Nonnull Tuple tuple);
}
