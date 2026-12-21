/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;

@FunctionalInterface
public interface JpaTupleExtractor<D> {

  @Nonnull
  D extract(@Nonnull JpaAbstractBaseProjection projection, @Nonnull Tuple tuple);

  default @Nullable D extractOrNull(
      @Nullable JpaAbstractBaseProjection projection, @Nonnull Tuple tuple) {
    if (projection == null) return null;
    return extract(projection, tuple);
  }
}
