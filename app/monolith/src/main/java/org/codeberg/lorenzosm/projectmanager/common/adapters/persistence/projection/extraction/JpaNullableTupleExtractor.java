/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;

@FunctionalInterface
public interface JpaNullableTupleExtractor<D> {

  @Nullable
  D extract(@Nonnull JpaAbstractBaseProjection projection, @Nonnull Tuple tuple);
}
