/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.allHold;

import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

public abstract class AbstractApplicationService<E extends AbstractBaseEntity>
    implements ApplicationService<E> {

  private final Repository<E, ?, ?> repository;

  protected AbstractApplicationService(@Nonnull Repository<E, ?, ?> repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public boolean existsToSatisfy(@Nonnull Specification<E> specification) {
    return repository.exists(specification, Tombstoned.EXCLUDE);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public boolean existsToSatisfy(
      @Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned) {
    return repository.exists(specification, tombstoned);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public boolean existsToSatisfyAll(@Nonnull List<Specification<E>> specifications) {
    return repository.exists(allHold(specifications), Tombstoned.EXCLUDE);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public boolean existsToSatisfyAll(
      @Nonnull List<Specification<E>> specifications, @Nonnull Tombstoned tombstoned) {
    return repository.exists(allHold(specifications), tombstoned);
  }
}
