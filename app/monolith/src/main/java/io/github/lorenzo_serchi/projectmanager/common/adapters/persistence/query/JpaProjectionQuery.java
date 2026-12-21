/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.apache.commons.lang3.function.TriFunction;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaNullableTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaExpression;

public class JpaProjectionQuery<E extends AbstractBaseEntity> extends JpaAbstractQuery<E> {

  private final CriteriaQuery<Tuple> cq;
  private final JpaAbstractBaseProjection projection;

  JpaProjectionQuery(
      @Nonnull JpaAbstractQuery<E> jpaQuery,
      @Nonnull JpaAbstractBaseProjection projection,
      @Nonnull CriteriaQuery<Tuple> cq) {
    super(jpaQuery);
    this.cq = Objects.requireNonNull(cq);
    this.projection = Objects.requireNonNull(projection);
    cq.select(cb.tuple(projection.getSelections()));
  }

  @Override
  public @Nonnull JpaProjectionQuery<E> filteringBy(
      @Nonnull TriFunction<From<?, E>, CriteriaBuilder, JpaContext, Predicate> filterSupplier) {
    super.filterInternal(filterSupplier);
    return this;
  }

  @Override
  public @Nonnull JpaProjectionQuery<E> sortingBy(
      @Nonnull BiFunction<Root<E>, JpaContext, JpaSortRules> sortRulesSupplier) {
    super.sortInternal(sortRulesSupplier);
    return this;
  }

  @Override
  public @Nonnull JpaProjectionQuery<E> setMaxResults(long limit) {
    super.setMaxResultsInternal(limit);
    return this;
  }

  public <U> @Nonnull List<U> loadAll(@Nonnull JpaTupleExtractor<U> resultExtractor) {
    return super.getResultsStream(cq)
        .map(tuple -> resultExtractor.extract(projection, tuple))
        .toList();
  }

  public <U, C extends Collection<U>> @Nonnull Map<Long, C> getAllGroupedById(
      @Nonnull JpaTupleExtractor<U> resultExtractor,
      @Nonnull String dbIdAlias,
      @Nonnull Collector<U, ?, C> collector) {
    return doGetAllGroupedById(resultExtractor, dbIdAlias, collector);
  }

  public <U> @Nonnull Map<Long, List<U>> getAllGroupedById(
      @Nonnull JpaTupleExtractor<U> resultExtractor, @Nonnull String dbIdAlias) {
    return doGetAllGroupedById(resultExtractor, dbIdAlias, toList());
  }

  private <U, C extends Collection<U>> @Nonnull Map<Long, C> doGetAllGroupedById(
      @Nonnull JpaTupleExtractor<U> resultExtractor,
      @Nonnull String dbIdAlias,
      @Nonnull Collector<U, ?, C> collector) {
    final List<Tuple> tuples = getResultsList(cq);
    return tuples.stream()
        .collect(
            groupingBy(
                tuple -> tuple.get(dbIdAlias, Long.class),
                mapping(tuple -> resultExtractor.extract(projection, tuple), collector)));
  }

  public <U, K> @Nonnull Map<K, U> getAllMappedBy(
      @Nonnull BiFunction<JpaAbstractBaseProjection, Tuple, K> keyExtractor,
      @Nonnull JpaTupleExtractor<U> valueExtractor) {
    return getResultsStream(cq)
        .collect(
            toMap(
                tuple -> keyExtractor.apply(projection, tuple),
                tuple -> valueExtractor.extract(projection, tuple)));
  }

  public <U, K> @Nonnull Map<K, U> getAllNonNullMappedBy(
      @Nonnull BiFunction<JpaAbstractBaseProjection, Tuple, K> keyExtractor,
      @Nonnull JpaNullableTupleExtractor<U> valueExtractor) {
    return getResultsStream(cq)
        .filter(tuple -> valueExtractor.extract(projection, tuple) != null)
        .collect(
            toMap(
                tuple -> keyExtractor.apply(projection, tuple),
                tuple -> valueExtractor.extract(projection, tuple)));
  }

  private @Nonnull List<Tuple> getResultsListGroupedById(@Nullable Long limit) {
    final List<Selection<?>> selections = projection.getSelections();
    if (limit != null) {
      final HibernateCriteriaBuilder hibernateCb = em.unwrap(Session.class).getCriteriaBuilder();
      final JpaExpression<Long> rowNumber =
          hibernateCb.rowNumber(
              hibernateCb
                  .createWindow()
                  .partitionBy(root.get(AbstractBaseEntity_.id))
                  .orderBy(getOrderArray()));
      selections.add(rowNumber.alias("rn"));
      addFilter(hibernateCb.lessThanOrEqualTo(rowNumber, limit + 1));
    }

    return getResultsStream(cq.select(cb.tuple(selections)), limit)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public <U, C extends BaseCursor<?>> @Nonnull CursoredPage<U> getCursoredPage(
      @Nonnull JpaTupleExtractor<U> resultExtractor,
      @Nonnull JpaCursorExtractor<C> cursorExtractor) {
    final Long limit = getLimitForPagination();
    return toPage(
        getResultsStream(cq, limit).collect(Collectors.toCollection(ArrayList::new)),
        resultExtractor,
        cursorExtractor,
        limit);
  }

  public <U, K, C extends BaseCursor<?>> @Nonnull Map<K, CursoredPage<U>> getCursoredPagesGroupedBy(
      @Nonnull BiFunction<JpaAbstractBaseProjection, Tuple, K> keyExtractor,
      @Nonnull JpaTupleExtractor<U> pageItemExtractor,
      @Nonnull JpaCursorExtractor<C> cursorExtractor,
      long limitPerPage) {
    return getResultsListGroupedById(getLimitForPagination()).stream()
        .collect(
            groupingBy(
                tuple -> keyExtractor.apply(projection, tuple),
                Collectors.collectingAndThen(
                    Collectors.toCollection(ArrayList::new),
                    tuples -> toPage(tuples, pageItemExtractor, cursorExtractor, limitPerPage))));
  }

  private <U, C extends BaseCursor<?>> @Nonnull CursoredPage<U> toPage(
      @Nonnull List<Tuple> tuples,
      @Nonnull JpaTupleExtractor<U> resultExtractor,
      @Nonnull JpaCursorExtractor<C> cursorExtractor,
      @Nullable Long limit) {
    final var page = CursoredPage.<U>newBuilder();
    // next cursor
    if (!tuples.isEmpty() && limit != null && tuples.size() >= limit) {
      final C nextCursor =
          cursorExtractor.extractCursor(projection, getSortRules(), tuples.removeLast());
      page.nextCursor(nextCursor);
    }
    // map tuples to DTOs
    final List<U> dtos =
        new ArrayList<>(
            tuples.stream().map(t1 -> resultExtractor.extract(projection, t1)).toList());
    if (getCursorDirection() == CursorDirection.NEXT) {
      page.items(dtos);
    } else {
      final List<U> reversedEntities = dtos.reversed();
      page.items(
          limit != null ? reversedEntities.subList(0, Math.toIntExact(limit)) : reversedEntities);
    }
    return page.build();
  }
}
