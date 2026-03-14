/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.repositories;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public interface BaseRepository<E extends AbstractBaseEntity> {

  void add(@Nonnull E entity);

  void addAll(@Nonnull Set<E> entities);

  void remove(@Nonnull E entity);

  void removeAll(@Nonnull Set<E> entities);
}
