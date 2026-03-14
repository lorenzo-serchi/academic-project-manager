/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRules;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination.CursorDirection;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.domain.model.repositories.NoLoadStrategyException;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;

/** Implementation note: this class is a Fragile Base Class. */
public abstract class JpaBaseRepository<E extends AbstractBaseEntity, C extends BaseCursor<E>>
    implements BaseRepository<E>, QueryRepository<E> {

  protected EntityManager em;
  private JpaBaseSpecificationMapper<E> specificationMapper;
  private Class<E> entityType;
  private JpaBaseSortRuleMapper<E, C> sortRuleMapper;
  private JpaRepositoryConfig config;

  protected JpaBaseRepository() {}

  protected JpaBaseRepository(
      @Nullable JpaBaseSpecificationMapper<E> specificationMapper,
      @Nullable JpaBaseSortRuleMapper<E, C> sortRuleMapper,
      @Nonnull Class<E> entityType,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.entityType = entityType;
    this.em = em;
    this.config = config;
  }

  protected JpaBaseRepository(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig config) {
    this.em = em;
    this.config = config;
  }

  /** Implementation note: avoid overriding this method, as {@link #addAll(Set)} depends on it. */
  @Override
  public void add(@Nonnull E entity) {
    if (entity.id() != null) {
      em.merge(entity);
    } else {
      em.persist(entity);
    }
  }

  @Override
  public void addAll(@Nonnull Set<E> entities) {
    int i = 0;
    for (E entity : entities) {
      if (i > 0 && i % config.jdbcBatchSize() == 0) {
        em.flush();
        em.clear();
      }
      add(entity);
      i++;
    }
  }

  /**
   * Implementation note: avoid overriding this method, as {@link #removeAll(Set)} depends on it.
   */
  @Override
  public void remove(@Nonnull E entity) {
    E managedEntity = em.contains(entity) ? entity : em.merge(entity);
    em.remove(managedEntity);
  }

  @Override
  public void removeAll(@Nonnull Set<E> entities) {
    int i = 0;
    for (E entity : entities) {
      if (i > 0 && i % config.jdbcBatchSize() == 0) {
        em.flush();
        em.clear();
      }
      remove(entity);
      i++;
    }
  }

  protected final <D> CursoredPage<D> findAll(
      @Nonnull Root<E> entity,
      @Nonnull Query<E, C> query,
      @Nonnull CriteriaQuery<D> cq,
      @Nonnull Function<D, C> cursorExtractor) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    // map filters
    Predicate filters = cb.conjunction();
    if (specificationMapper != null) {
      filters =
          cb.and(filters, specificationMapper.toCriteriaPredicate(query.filters(), entity, cq, cb));
    }

    // set the limit
    long limit = query.limit();
    if (limit == 0L) {
      return CursoredPage.emptyPage();
    } else {
      if (query.cursorDirection() == CursorDirection.NEXT) {
        // extra one is for the first record of the next page
        limit += 1;
      } else {
        // fetch 2 previous pages plus the record pointed at by the current cursor
        limit = 2 * limit + 1;
      }
    }

    // map ordering
    JpaSortRules sortRules =
        sortRuleMapper.toJpaSortRules(
            query.cursor(), query.cursorDirection(), query.sortRules(), entity, cb);

    // fetch results
    final List<D> entities =
        em.createQuery(
                cq.where(cb.and(filters, sortRules.orderPredicate()))
                    .orderBy(sortRules.orderList()))
            .setMaxResults(Math.toIntExact(limit))
            .getResultList();

    // build page
    final var page = CursoredPage.<D>newBuilder();
    if (!entities.isEmpty() && entities.size() >= limit) {
      final BaseCursor<E> nextCursor = cursorExtractor.apply(entities.removeLast());
      page.nextCursor(nextCursor);
    }

    if (query.cursorDirection() == CursorDirection.NEXT) {
      page.data(entities);
    } else {
      final List<D> reversedEntities = entities.reversed();
      page.data(reversedEntities.subList(0, Math.toIntExact(query.limit())));
    }

    return page.build();
  }

  protected final <T extends E> @Nonnull TypedQuery<T> applyLoadStrategy(
      @Nonnull TypedQuery<T> q, @Nonnull EntityLoadStrategy<T> loadStrategy) {
    try {
      return q.setHint("jakarta.persistence.loadgraph", loadStrategy.strategyId());
    } catch (NoLoadStrategyException e) {
      return q;
    }
  }

  @Override
  public boolean exists(@Nonnull Specification<E> specification) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<E> entity = cq.from(entityType);
    final Predicate filters =
        specificationMapper.toCriteriaPredicate(specification, entity, cq, cb);
    return em.createQuery(cq.select(cb.count(entity)).where(filters)).getSingleResult() > 0;
  }
}
