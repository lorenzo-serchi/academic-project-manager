/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.repository;

import jakarta.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

public interface Repository<E extends BaseEntity<?>, I, F extends EntityLoadableField>
    extends BasicRepository<E> {

  void removeById(@Nonnull I id);

  /**
   * Returns {@code true} iff at least one entity matches the specification using the provided
   * {@code tombstoned} inclusion policy.
   */
  boolean exists(@Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned);

  /**
   * Returns {@code true} iff at least one entity matches the {@code specification}. Tombstoned
   * entities are excluded.
   */
  boolean exists(@Nonnull Specification<E> specification);

  /**
   * Returns {@code true} iff at least one entity matches all the {@code specifications}. Tombstoned
   * entities are excluded.
   */
  boolean existsMatchingAll(@Nonnull List<Specification<E>> specifications);

  /**
   * Returns the number of records matching the {@code specification}, using the provided {@code
   * tombstoned} inclusion policy.
   */
  long countBy(@Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned);

  /**
   * Returns the number of records matching the {@code specification}. Tombstoned entities are
   * excluded.
   */
  long countBy(@Nonnull Specification<E> specification);

  /**
   * Loads the entity of type {@code E} with identifier matching the supplied {@code id}, and
   * applying the provided {@code loadStrategy}
   */
  Optional<E> loadById(@Nonnull I id, @Nonnull EntityLoadStrategy<F> loadStrategy);

  /**
   * Loads the entity of type {@code E} with identifier matching the supplied {@code id}.
   *
   * <p>Tombstoned entities are excluded.
   */
  Optional<E> loadById(@Nonnull I id);

  /**
   * Loads the entity of type {@code E} matching the supplied {@code specification}, and applying
   * the provided {@code loadStrategy}.
   */
  Optional<E> loadBy(
      @Nonnull Specification<E> specification, @Nonnull EntityLoadStrategy<F> loadStrategy);

  /**
   * Loads the entity of type {@code E} matching the provided {@code specification}
   *
   * <p>Tombstoned entities are excluded.
   */
  Optional<E> loadBy(@Nonnull Specification<E> specification);

  Set<E> loadAll(
      @Nonnull Specification<E> specification, @Nonnull EntityLoadStrategy<F> loadStrategy);

  @Nonnull
  Set<E> loadAll(@Nonnull Specification<E> specification);
}
