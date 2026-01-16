/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.domain.model.BaseEntity;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.domain.model.repositories.NoLoadStrategyException;
import org.codeberg.lorenzosm.common.util.Cursor;
import org.codeberg.lorenzosm.common.util.CursoredPage;

/** Implementation note: this class is a Fragile Base Class. */
public abstract class JpaBaseRepository<E extends AbstractBaseEntity>
    implements BaseRepository<E>, QueryRepository<E> {

  private static final long DEFAULT_START_ID = 1L;
  private static final long DEFAULT_LIMIT = 20L;
  protected EntityManager em;
  private JpaBaseSpecificationMapper<E> specificationMapper;
  private Class<E> entityType;
  private JpaBaseSortRuleMapper<E> sortRuleMapper;
  private JpaRepositoryConfig config;

  protected JpaBaseRepository() {}

  protected JpaBaseRepository(
      @Nullable JpaBaseSpecificationMapper<E> specificationMapper,
      @Nullable JpaBaseSortRuleMapper<E> sortRuleMapper,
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

  /** Implementation note: avoid overriding this method, as {@link #addAll(Set)} depends on it). */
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

  protected final <D extends BaseEntity> CursoredPage<D> findAll(
      @Nonnull Root<E> entity, @Nonnull Query<E> query, @Nonnull CriteriaQuery<D> cq) {
    CriteriaBuilder cb = em.getCriteriaBuilder();

    // extract the filters predicate
    Predicate filters = cb.conjunction();
    if (specificationMapper != null) {
      filters =
          cb.and(filters, specificationMapper.toCriteriaPredicate(query.filters(), entity, cq, cb));
    }

    // create the cursor predicate and ordering
    final Cursor queryCursor = query.cursor();
    final long startId;
    if (queryCursor != null) {
      startId = Math.max(DEFAULT_START_ID, queryCursor.key());
    } else {
      startId = DEFAULT_START_ID;
    }
    final Long queryLimit = query.limit();
    final long limit;
    if (queryLimit != null) {
      limit = Math.max(0L, queryLimit);
      if(limit == 0L){
        return CursoredPage.emptyPage();
      }
    } else {
      limit = DEFAULT_LIMIT;
    }

    final Predicate cursorPredicate =
        switch (query.cursorDirection()) {
          case NEXT -> cb.greaterThanOrEqualTo(entity.get(AbstractBaseEntity_.id), startId);
          case PREV -> cb.lessThan(entity.get(AbstractBaseEntity_.id), startId);
        };
    final Order cursorOrder = cb.asc(entity.get(AbstractBaseEntity_.id));

    // prepare sorting
    final List<Order> order = new ArrayList<>();
    if (sortRuleMapper != null && query.sortRule() != null) {
      order.addAll(sortRuleMapper.toCriteriaOrder(query.sortRule(), entity, cb));
    }
    order.addLast(cursorOrder);

    // fetch results
    final List<D> entities =
        em.createQuery(cq.where(cb.and(filters, cursorPredicate)).orderBy(order))
            .setMaxResults(Math.toIntExact(limit + 1))
            .getResultList();

    // build page
    final var page = CursoredPage.<D>newBuilder();
    if (!entities.isEmpty() && entities.size() > limit) {
      final Cursor nextCursor =
          switch (query.cursorDirection()) {
            case NEXT -> new Cursor(entities.removeLast().id());
            case PREV -> new Cursor(entities.removeFirst().id());
          };
      page.nextCursor(nextCursor);
    }

    return page.data(entities).build();
  }

  protected final @Nonnull TypedQuery<E> applyLoadStrategy(
      @Nonnull TypedQuery<E> q, @Nonnull EntityLoadStrategy<E> loadStrategy) {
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
