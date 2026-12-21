/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.allHold;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;

public abstract class JpaAbstractRepository<
        E extends BaseEntity<?>, I, F extends EntityLoadableField>
    extends JpaAbstractBasicRepository<E> implements Repository<E, I, F> {

  private JpaBaseSpecificationMapper<E, ?> specificationMapper;
  private Function<I, Specification<E>> idSpecification;
  private Supplier<Specification<E>> tombstonedSpecification;

  protected JpaAbstractRepository() {}

  protected JpaAbstractRepository(
      @Nonnull Class<E> entityType,
      @Nonnull Function<I, Specification<E>> idSpecification,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull EntityManager em) {
    super(entityType, jpaUtils, config, em);
    this.idSpecification = idSpecification;
    this.tombstonedSpecification = tombstonedSpecification;
    this.specificationMapper = specificationMapper;
  }

  @Override
  public void removeById(@Nonnull I id) {
    jpaUtils.removeAllBy(entityType, idSpecification.apply(id), specificationMapper);
  }

  @Override
  public boolean exists(@Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned) {
    return jpaUtils.countBy(
            entityType, specification, specificationMapper, tombstoned, tombstonedSpecification)
        > 0;
  }

  @Override
  public boolean exists(@Nonnull Specification<E> specification) {
    return jpaUtils.countBy(
            entityType,
            specification,
            specificationMapper,
            Tombstoned.EXCLUDE,
            tombstonedSpecification)
        > 0;
  }

  @Override
  public boolean existsMatchingAll(@Nonnull List<Specification<E>> specifications) {
    return jpaUtils.countBy(
            entityType,
            allHold(specifications),
            specificationMapper,
            Tombstoned.EXCLUDE,
            tombstonedSpecification)
        > 0;
  }

  @Override
  public long countBy(@Nonnull Specification<E> specification, @Nonnull Tombstoned tombstoned) {
    return jpaUtils.countBy(
        entityType, specification, specificationMapper, tombstoned, tombstonedSpecification);
  }

  @Override
  public long countBy(@Nonnull Specification<E> specification) {
    return jpaUtils.countBy(
        entityType,
        specification,
        specificationMapper,
        Tombstoned.EXCLUDE,
        tombstonedSpecification);
  }

  @Override
  public Optional<E> loadById(@Nonnull I id, @Nonnull EntityLoadStrategy<F> loadStrategy) {
    return jpaUtils.loadBy(
        entityType,
        idSpecification.apply(id),
        specificationMapper,
        loadStrategy,
        tombstonedSpecification,
        this::toEntityGraph);
  }

  @Override
  public Optional<E> loadById(@Nonnull I id) {
    return jpaUtils.loadBy(
        entityType,
        idSpecification.apply(id),
        specificationMapper,
        EntityLoadStrategy.ofDefault(),
        tombstonedSpecification,
        this::toEntityGraph);
  }

  @Override
  public Optional<E> loadBy(
      @Nonnull Specification<E> specification, @Nonnull EntityLoadStrategy<F> loadStrategy) {
    return jpaUtils.loadBy(
        entityType,
        specification,
        specificationMapper,
        loadStrategy,
        tombstonedSpecification,
        this::toEntityGraph);
  }

  @Override
  public Optional<E> loadBy(@Nonnull Specification<E> specification) {
    return jpaUtils.loadBy(
        entityType,
        specification,
        specificationMapper,
        EntityLoadStrategy.ofDefault(),
        tombstonedSpecification,
        this::toEntityGraph);
  }

  @Override
  public @Nonnull Set<E> loadAll(
      @Nonnull Specification<E> specification, @Nonnull EntityLoadStrategy<F> loadStrategy) {
    return jpaUtils.loadAll(
        entityType,
        specification,
        specificationMapper,
        loadStrategy,
        tombstonedSpecification,
        this::toEntityGraph);
  }

  @Override
  public @Nonnull Set<E> loadAll(@Nonnull Specification<E> specification) {
    return jpaUtils.loadAll(
        entityType,
        specification,
        specificationMapper,
        EntityLoadStrategy.ofDefault(),
        tombstonedSpecification,
        this::toEntityGraph);
  }

  protected @Nonnull EntityGraph<E> toEntityGraph(@Nonnull Set<F> fieldsToLoad) {
    throw new UnsupportedOperationException(
        "Entity loadable fields not supported for entity " + entityType + ".");
  }
}
