/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

import jakarta.annotation.Nonnull;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

public interface ApplicationService<E extends AbstractBaseEntity> {

  /**
   * Returns {@code true} iff at least one entity exists to satisfy the {@code specification}.
   * Tombstoned entities are excluded.
   */
  boolean existsToSatisfy(@Nonnull Specification<E> specification);

  /**
   * Returns {@code true} iff at least one entity exists to satisfy the {@code specification} using
   * the provided {@code tombstoned} inclusion policy.
   */
  boolean existsToSatisfy(@Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned);

  /**
   * Returns {@code true} iff at least one entity exists to satisfy all the {@code specifications}.
   * Tombstoned entities are excluded.
   */
  boolean existsToSatisfyAll(@Nonnull List<Specification<E>> specifications);

  /**
   * Returns {@code true} iff at least one entity exists to satisfy all the {@code specifications}
   * using the provided {@code tombstoned} inclusion policy.
   */
  boolean existsToSatisfyAll(
      @Nonnull List<Specification<E>> specifications, @Nonnull Tombstoned tombstoned);
}
