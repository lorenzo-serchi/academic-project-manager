/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRules.emptySortRules;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.apache.commons.lang3.function.TriFunction;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.locking.JpaLockModeMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.query.JpaQuery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListQuery;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.projectmanager.common.application.util.BaseCursor;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.Tombstoned;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.BaseEntity;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.MultipleResultsException;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class JpaBaseUtils implements JpaUtils {

  private static final String KEY_ROOT_ALIAS = "key";
  private static final String KEY_DB_ID_ALIAS = "key_id";
  private static final String VALUE_ALIAS = "value";
  private static final Logger log = LoggerFactory.getLogger(JpaBaseUtils.class);
  protected EntityManager em;
  private JpaLockModeMapper lockModeMapper;

  protected JpaBaseUtils() {}

  protected JpaBaseUtils(@Nonnull EntityManager em, @Nonnull JpaLockModeMapper lockModeMapper) {
    this.em = em;
    this.lockModeMapper = lockModeMapper;
  }

  @Override
  public <E extends BaseEntity<?>> void add(@Nonnull E entity) {
    doAdd(entity);
  }

  @Override
  public <E extends BaseEntity<?>> void addAll(@Nonnull Set<E> entities, int jdbcBatchSize) {
    int i = 0;
    for (E entity : entities) {
      if (i > 0 && i % jdbcBatchSize == 0) {
        em.flush();
        em.clear();
      }
      doAdd(entity);
      i++;
    }
  }

  @Override
  public <E extends BaseEntity<?>> void remove(@Nonnull E entity) {
    doRemove(entity);
  }

  @Override
  public <E extends BaseEntity<?>> void removeAll(@Nonnull Set<E> entities, int jdbcBatchSize) {
    int i = 0;
    for (E entity : entities) {
      if (i > 0 && i % jdbcBatchSize == 0) {
        em.flush();
        em.clear();
      }
      doRemove(entity);
      i++;
    }
  }

  @Override
  public <E extends BaseEntity<?>> void removeAllBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaDelete<E> delete = cb.createCriteriaDelete(entityType);
    final Root<E> entity = delete.from(entityType);
    // map filters
    final Predicate filters =
        specificationMapper.toCriteriaPredicate(specification, entity, cb, JpaContext.from(delete));
    em.createQuery(delete.where(filters)).executeUpdate();
  }

  @Override
  public @Nonnull <E extends BaseEntity<?>, F extends EntityLoadableField> Optional<E> loadBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull EntityLoadStrategy<F> loadStrategy,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull Function<Set<F>, EntityGraph<E>> toEntityGraphMapper) {
    final Set<E> result =
        doLoadAll(
            entityType,
            specification,
            specificationMapper,
            loadStrategy,
            tombstonedSpecification,
            toEntityGraphMapper);
    if (result.size() > 1) {
      throw new MultipleResultsException();
    }
    return result.stream().findFirst();
  }

  @Override
  public @Nonnull <E extends BaseEntity<?>, F extends EntityLoadableField> Set<E> loadAll(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull EntityLoadStrategy<F> loadStrategy,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull Function<Set<F>, EntityGraph<E>> toEntityGraphMapper) {
    return doLoadAll(
        entityType,
        specification,
        specificationMapper,
        loadStrategy,
        tombstonedSpecification,
        toEntityGraphMapper);
  }

  // FIXME [maintainability] [dry] use the JpaQuery abstraction instead
  @Override
  public @Nonnull <
          E extends BaseEntity<?>,
          D extends EntityDto,
          F extends ListOptionalField,
          C extends BaseCursor<?>,
          P extends JpaAbstractBaseProjection,
          Q extends ListQuery<E, F, C>>
      CursoredPage<D> findAll(
          @Nonnull Q query,
          @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
          @Nullable JpaAbstractSortRuleMapper<E, C> sortRuleMapper,
          @Nonnull JpaProjectionBundle<E, D, C, P, F, Q> projectionBundle,
          @Nullable OptionalFieldsJob<F> optionalFieldsJob,
          @Nonnull Class<E> entityType) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<E> entity = cq.from(entityType);

    // to reuse joins in projection, filtering, and ordering
    final JpaContext ctx = JpaContext.from(cq);

    // projection
    final P projection =
        projectionBundle.project(
            entity,
            query,
            optionalFieldsJob != null ? optionalFieldsJob : OptionalFieldsJob.of(emptySet()),
            ctx);
    cq.select(cb.tuple(projection.getSelections()));

    // map filters
    final Predicate filters =
        specificationMapper.toCriteriaPredicate(query.filters(), entity, cb, ctx);

    // set the limit
    final int limit;
    if (query.limit() == 0L) {
      return CursoredPage.emptyPage();
    } else {
      if (query.cursorDirection() == CursorDirection.NEXT) {
        // extra one is for the first record of the next page
        limit = query.limit() + 1;
      } else {
        // fetch 2 previous pages plus the record pointed at by the current cursor
        limit = 2 * query.limit() + 1;
      }
    }

    // map ordering
    final Predicate orderPredicate;
    final JpaSortRules sortRules;
    final List<Order> orderList;
    if (sortRuleMapper != null) {
      sortRules =
          sortRuleMapper.toJpaSortRules(
              query.cursor(), query.cursorDirection(), query.sortRules(), entity, ctx);
      orderPredicate = sortRules.getCursorPredicate();
      orderList = sortRules.asList();
    } else {
      orderPredicate = cb.conjunction();
      sortRules = emptySortRules(cb);
      orderList = emptyList();
    }

    // fetch results
    final List<Tuple> tuples =
        em.createQuery(cq.distinct(true).where(cb.and(filters, orderPredicate)).orderBy(orderList))
            .setMaxResults(Math.toIntExact(limit))
            .getResultList();

    // build page
    final var page = CursoredPage.<D>newBuilder();
    if (!tuples.isEmpty() && tuples.size() >= limit) {
      final BaseCursor<?> nextCursor =
          projectionBundle.extractCursor(projection, sortRules, tuples.removeLast());
      page.nextCursor(nextCursor);
    }
    final List<D> dtos =
        new ArrayList<>(
            tuples.stream().map(t1 -> projectionBundle.extractEntityDto(projection, t1)).toList());
    if (query.cursorDirection() == CursorDirection.NEXT) {
      page.items(dtos);
    } else {
      final List<D> reversedEntities = dtos.reversed();
      page.items(reversedEntities.subList(0, Math.toIntExact(limit)));
    }
    return page.build();
  }

  @Override
  public <
          E extends AbstractBaseEntity,
          D extends EntityDto,
          F extends ListOptionalField,
          C extends BaseCursor<Long>,
          P extends JpaAbstractBaseProjection,
          Q extends ListQuery<E, F, C>>
      @Nonnull Map<Long, CursoredPage<D>> findAllGroupedBy(
          @Nonnull TriFunction<From<?, E>, From<?, E>, JpaContext, Predicate> keyValueJoinCondition,
          @Nullable Specification<E> keySpecification,
          @Nullable Specification<E> valueSpecification,
          @Nonnull JpaBaseSpecificationMapper<E, Long> specificationMapper,
          @Nonnull List<? extends SortRule> valueSortRules,
          @Nonnull JpaAbstractSortRuleMapper<E, C> sortRuleMapper,
          @Nonnull JpaProjectionBundle<E, D, C, P, F, Q> projectionBundle,
          @Nonnull Supplier<C> cursorSupplier,
          long limitPerPage,
          @Nonnull Class<E> entityType) {
    return JpaQuery.from(entityType, em)
        .project(
            (valueEntity, ctx) -> {
              final Root<E> keyEntity = ctx.fromNew(entityType, KEY_ROOT_ALIAS);
              return JpaBasicProjection.newBuilder()
                  .addSelection(keyEntity.get(AbstractBaseEntity_.id).alias(KEY_DB_ID_ALIAS))
                  .addProjection(
                      projectionBundle.projectNonOptionalFields(valueEntity, ctx),
                      projectionBundle.getProjectionType(),
                      VALUE_ALIAS)
                  .build();
            })
        .filteringBy(
            (valueEntity, cb, ctx) -> {
              final Root<E> keyEntity = ctx.fromExisting(entityType, KEY_ROOT_ALIAS);
              Predicate filters = keyValueJoinCondition.apply(keyEntity, valueEntity, ctx);
              if (keySpecification != null) {
                filters =
                    cb.and(
                        filters,
                        specificationMapper.toCriteriaPredicate(
                            keySpecification, keyEntity, cb, ctx));
              }
              if (valueSpecification != null) {
                filters =
                    cb.and(
                        filters,
                        specificationMapper.toCriteriaPredicate(
                            valueSpecification, valueEntity, cb, ctx));
              }
              return filters;
            })
        .sortingBy(
            (resource, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    cursorSupplier.get(), CursorDirection.NEXT, valueSortRules, resource, ctx))
        .getCursoredPagesGroupedBy(
            (proj, tuple) -> proj.get(KEY_DB_ID_ALIAS, Long.class, tuple),
            (proj, tuple) ->
                projectionBundle.extractEntityDto(
                    proj.get(VALUE_ALIAS, projectionBundle.getProjectionType()), tuple),
            (proj, jpaSortRules, tuple) ->
                projectionBundle.extractCursor(
                    proj.get(VALUE_ALIAS, projectionBundle.getProjectionType()),
                    jpaSortRules,
                    tuple),
            limitPerPage);
  }

  @Override
  public <E extends BaseEntity<?>> long countBy(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull Tombstoned tombstoned,
      @Nullable Supplier<Specification<E>> tombstonedSpecification) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final JpaContext ctx = JpaContext.from(cq);
    final Root<E> entity = ctx.from(entityType);

    // map filters
    final Predicate filters =
        specificationMapper.toCriteriaPredicate(specification, entity, cb, ctx);

    // map tombstoned predicate
    final Predicate tombstonedPredicate =
        isTombstonedInternal(
            entityType, entity, tombstoned, tombstonedSpecification, specificationMapper, ctx);

    return em.createQuery(cq.select(cb.count(entity)).where(cb.and(filters, tombstonedPredicate)))
        .getSingleResult();
  }

  @Override
  public @Nonnull Expression<String> truncateWithEllipsis(
      @Nonnull Expression<String> text, @Nullable Integer cutoff) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    if (cutoff == null) {
      return text;
    }
    final Expression<String> truncated = cb.substring(text, 1, cutoff);
    final Expression<String> truncatedWithEllipsis = cb.concat(truncated, cb.literal("..."));
    return cb.<String>selectCase()
        .when(cb.greaterThanOrEqualTo(cb.length(text), cutoff + 1), truncatedWithEllipsis)
        .otherwise(truncated);
  }

  @Override
  public @Nonnull String getSubstringPattern(
      @Nonnull String substring, char escapeChar, boolean lowercase) {
    final String processed = toLowerCase(substring, lowercase);
    return "%" + escapePattern(processed, escapeChar) + "%";
  }

  @Override
  public @Nonnull Expression<String> escapePattern(@Nonnull Expression<String> pattern) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final Expression<String> escapeString = cb.literal("#");
    return cb.replace(
        cb.replace(
            cb.replace(pattern, escapeString, cb.concat(escapeString, escapeString)),
            cb.literal("%"),
            cb.concat(escapeString, cb.literal("%"))),
        cb.literal("_"),
        cb.concat(escapeString, cb.literal("_")));
  }

  private @Nonnull <E extends BaseEntity<?>, T extends E> TypedQuery<T> setHints(
      @Nonnull TypedQuery<T> q,
      @Nullable EntityGraph<E> loadGraph,
      @Nonnull LockModeType lockModeType) {
    if (loadGraph != null) {
      q.setHint("jakarta.persistence.loadgraph", loadGraph);
    }
    return q.setLockMode(lockModeType);
  }

  private @Nonnull String toLowerCase(@Nonnull String string, boolean lowercase) {
    if (lowercase) {
      return string.toLowerCase();
    } else return string;
  }

  private <E extends BaseEntity<?>> void doAdd(@Nonnull E entity) {
    if (entity.getId() != null) {
      em.merge(entity);
    } else {
      em.persist(entity);
    }
  }

  private <E extends BaseEntity<?>> void doRemove(@Nonnull E entity) {
    E managedEntity = em.contains(entity) ? entity : em.merge(entity);
    em.remove(managedEntity);
  }

  private @Nonnull <E extends BaseEntity<?>, F extends EntityLoadableField> Set<E> doLoadAll(
      @Nonnull Class<E> entityType,
      @Nonnull Specification<E> specification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull EntityLoadStrategy<F> loadStrategy,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull Function<Set<F>, EntityGraph<E>> toEntityGraphMapper) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<E> cq = cb.createQuery(entityType);
    final Root<E> entity = cq.from(entityType);

    // to reuse joins in filtering
    final JpaContext ctx = JpaContext.from(cq);

    // map load graph
    final EntityGraph<E> loadGraph = toEntityGraphMapper.apply(loadStrategy.fieldsToLoad());

    // map lock mode
    final LockModeType lockModeType = lockModeMapper.toJpa(loadStrategy.lockType());

    // map filters
    final Predicate filters =
        specificationMapper.toCriteriaPredicate(specification, entity, cb, ctx);

    // create tombstone predicate
    final Predicate tombstonedPredicate =
        isTombstonedInternal(
            entityType,
            entity,
            loadStrategy.tombstoned(),
            tombstonedSpecification,
            specificationMapper,
            ctx);

    final TypedQuery<E> typedQuery = em.createQuery(cq.where(cb.and(filters, tombstonedPredicate)));

    // fetch results
    return setHints(typedQuery, loadGraph, lockModeType)
        .getResultStream()
        .collect(Collectors.toSet());
  }

  private @Nonnull <E extends BaseEntity<?>> Predicate isTombstonedInternal(
      @Nonnull Class<E> entityType,
      @Nonnull Root<E> entityRoot,
      @Nonnull Tombstoned tombstoned,
      @Nullable Supplier<Specification<E>> tombstonedSpecification,
      @Nonnull JpaBaseSpecificationMapper<E, ?> specificationMapper,
      @Nonnull JpaContext ctx) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    if (tombstonedSpecification != null) {
      final Specification<E> spec =
          switch (tombstoned) {
            case INCLUDE -> TrueSpec.instance();
            case EXCLUDE -> tombstonedSpecification.get().negate();
            case ONLY -> tombstonedSpecification.get();
          };
      return specificationMapper.toCriteriaPredicate(spec, entityRoot, cb, ctx);
    } else {
      if (log.isDebugEnabled() && tombstoned != Tombstoned.INCLUDE) {
        log.debug(
            "No specification defined for identifying tombstoned entities of type {}. All entities will be searched.",
            entityType);
      }
      return cb.conjunction();
    }
  }

  private @Nonnull String escapePattern(@Nonnull String pattern, char escapeChar) {
    final String escapeString = String.valueOf(escapeChar);
    return pattern
        .replace(escapeString, escapeString + escapeString)
        .replace("%", escapeString + "%")
        .replace("_", escapeString + "_");
  }
}
