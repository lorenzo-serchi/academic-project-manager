/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application;

import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public abstract class AbstractApplicationService<E extends AbstractBaseEntity>
    implements ApplicationService<E> {

  private final QueryRepository<E> queryRepository;

  protected AbstractApplicationService(@Nonnull QueryRepository<E> queryRepository) {
    this.queryRepository = queryRepository;
  }

  @Transactional
  @MapPersistenceExceptions
  public boolean existsToSatisfy(@Nonnull Specification<E> specification) {
    return queryRepository.exists(specification);
  }
}
