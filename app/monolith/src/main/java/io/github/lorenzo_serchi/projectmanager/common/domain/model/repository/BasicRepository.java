/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.repository;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

public interface BasicRepository<E extends BaseEntity<?>> {

  void add(@Nonnull E entity);

  void addAll(@Nonnull Set<E> entities);

  void remove(@Nonnull E entity);

  void removeAll(@Nonnull Set<E> entities);
}
