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
public interface JpaNullableTupleExtractor<D> {

  @Nullable
  D extract(@Nonnull JpaAbstractBaseProjection projection, @Nonnull Tuple tuple);
}
