/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityManager;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.BasicRepository;

public abstract class JpaAbstractBasicRepository<E extends BaseEntity<?>>
    implements BasicRepository<E> {

  protected JpaUtils jpaUtils;
  protected EntityManager em;
  protected Class<E> entityType;
  protected JpaRepositoryConfig config;

  protected JpaAbstractBasicRepository() {}

  protected JpaAbstractBasicRepository(
      @Nonnull Class<E> entityType,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull EntityManager em) {
    this.entityType = entityType;
    this.jpaUtils = jpaUtils;
    this.config = config;
    this.em = em;
  }

  @Override
  public void add(@Nonnull E entity) {
    jpaUtils.add(entity);
  }

  @Override
  public void addAll(@Nonnull Set<E> entities) {
    jpaUtils.addAll(entities, config.jdbcBatchSize());
  }

  @Override
  public void remove(@Nonnull E entity) {
    jpaUtils.remove(entity);
  }

  @Override
  public void removeAll(@Nonnull Set<E> entities) {
    jpaUtils.removeAll(entities, config.jdbcBatchSize());
  }
}
