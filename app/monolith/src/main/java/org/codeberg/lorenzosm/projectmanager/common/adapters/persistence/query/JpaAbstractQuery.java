/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.apache.commons.lang3.function.TriFunction;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;

// TODO [feature] add support for providing a cursor to resume pagination from
public abstract class JpaAbstractQuery<E extends AbstractBaseEntity> {

  private static final CursorDirection DEFAULT_CURSOR_DIRECTION = CursorDirection.NEXT;

  protected final Class<E> rootType;
  protected final EntityManager em;
  protected final CriteriaBuilder cb;
  private final CursorDirection cursorDirection;
  protected JpaContext ctx;
  protected Root<E> root;
  private @Nullable Long limit;
  private @Nullable Predicate filters;
  private @Nullable JpaSortRules sortRules;
  private @Nullable Predicate orderPredicate;
  private @Nullable Order[] orderArray;

  private JpaAbstractQuery(
      @Nonnull Class<E> rootType,
      @Nonnull EntityManager em,
      @Nonnull JpaContext ctx,
      @Nullable Root<E> root,
      @Nullable Long limit,
      @Nullable Predicate filters,
      @Nullable CursorDirection cursorDirection,
      @Nullable JpaSortRules sortRules,
      @Nullable Predicate orderPredicate,
      @Nullable Order[] orderArray) {
    this.rootType = Objects.requireNonNull(rootType);
    this.em = Objects.requireNonNull(em);
    this.cb = em.getCriteriaBuilder();
    this.ctx = ctx;
    this.root = root != null ? root : ctx.from(rootType);
    this.limit = limit;
    this.filters = filters;
    this.cursorDirection = cursorDirection != null ? cursorDirection : DEFAULT_CURSOR_DIRECTION;
    this.sortRules = sortRules;
    this.orderPredicate = orderPredicate;
    this.orderArray = orderArray != null ? Arrays.copyOf(orderArray, orderArray.length) : null;
  }

  protected JpaAbstractQuery(
      @Nonnull Class<E> rootType, @Nonnull EntityManager em, @Nonnull CriteriaQuery<?> cq) {
    this(rootType, em, JpaContext.from(cq), null, null, null, null, null, null, null);
  }

  protected JpaAbstractQuery(@Nonnull JpaAbstractQuery<E> other) {
    this(
        other.rootType,
        other.em,
        other.ctx,
        other.root,
        other.limit,
        other.filters,
        other.cursorDirection,
        other.sortRules,
        other.orderPredicate,
        other.orderArray);
  }

  @Nonnull
  JpaSortRules getSortRules() {
    return sortRules != null ? sortRules : JpaSortRules.emptySortRules(cb);
  }

  @Nonnull
  CursorDirection getCursorDirection() {
    return cursorDirection;
  }

  public @Nonnull JpaProjectionQuery<E> project(
      @Nonnull BiFunction<From<?, E>, JpaContext, JpaAbstractBaseProjection> projectionSupplier) {
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    this.ctx = JpaContext.from(cq);
    this.root = cq.from(rootType);
    return new JpaProjectionQuery<>(this, projectionSupplier.apply(root, ctx), cq);
  }

  public @Nonnull JpaProjectionQuery<E> projectFromRoot(
      @Nonnull BiFunction<Root<E>, JpaContext, JpaAbstractBaseProjection> projectionSupplier) {
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    this.ctx = JpaContext.from(cq);
    this.root = cq.from(rootType);
    return new JpaProjectionQuery<>(this, projectionSupplier.apply(root, ctx), cq);
  }

  public abstract @Nonnull JpaAbstractQuery<E> filteringBy(
      @Nonnull TriFunction<From<?, E>, CriteriaBuilder, JpaContext, Predicate> filterSupplier);

  public abstract @Nonnull JpaAbstractQuery<E> sortingBy(
      @Nonnull BiFunction<Root<E>, JpaContext, JpaSortRules> sortRulesSupplier);

  public abstract @Nonnull JpaAbstractQuery<E> setMaxResults(long limit);

  protected final void filterInternal(
      @Nonnull TriFunction<From<?, E>, CriteriaBuilder, JpaContext, Predicate> filterSupplier) {
    this.filters = filterSupplier.apply(root, cb, ctx);
  }

  protected final void addFilter(@Nonnull Predicate predicate) {
    this.filters = cb.and(filters, predicate);
  }

  protected final void sortInternal(
      @Nonnull BiFunction<Root<E>, JpaContext, JpaSortRules> sortRulesSupplier) {
    this.sortRules = sortRulesSupplier.apply(root, ctx);
    this.orderPredicate = sortRules.getCursorPredicate();
    this.orderArray = sortRules.asArray();
  }

  protected final void setMaxResultsInternal(long limit) {
    this.limit = limit;
  }

  protected final <U> @Nonnull Stream<U> getResultsStream(@Nonnull CriteriaQuery<U> cq) {
    return getResultsStream(cq, this.limit);
  }

  protected final <U> @Nonnull Stream<U> getResultsStream(
      @Nonnull CriteriaQuery<U> cq, @Nonnull Path<U> resultPath) {
    return em.createQuery(
            cq.select(resultPath).where(cb.and(filters, orderPredicate)).orderBy(orderArray))
        .getResultStream();
  }

  protected final <U> @Nonnull Stream<U> getResultsStream(
      @Nonnull CriteriaQuery<U> cq, @Nullable Long limit) {
    Predicate compositeFilters = cb.conjunction();
    if (filters != null) {
      compositeFilters = cb.and(compositeFilters, filters);
    }
    if (orderPredicate != null) {
      compositeFilters = cb.and(compositeFilters, orderPredicate);
    }
    final TypedQuery<U> tq = em.createQuery(cq.where(compositeFilters));
    if (orderArray != null) {
      cq.orderBy(orderArray);
    }
    if (limit == null) {
      return tq.getResultStream();
    } else if (limit == 0L) {
      return Stream.empty();
    } else {
      return tq.setMaxResults(Math.toIntExact(limit)).getResultStream();
    }
  }

  protected final <U> @Nonnull List<U> getResultsList(@Nonnull CriteriaQuery<U> cq) {
    return getResultsStream(cq, this.limit).toList();
  }

  protected final <U> @Nonnull List<U> getResultList(
      @Nonnull CriteriaQuery<U> cq, @Nonnull Long limit) {
    return getResultsStream(cq, limit).toList();
  }

  protected final @Nullable Long getLimit() {
    return limit;
  }

  protected final @Nullable Order[] getOrderArray() {
    return orderArray;
  }

  protected final @Nullable Long getLimitForPagination() {
    if (limit != null) {
      // if NEXT: extra one is for the first record of the next page
      // if PREV: fetch 2 previous pages plus the record pointed at by the current cursor
      return Objects.requireNonNull(cursorDirection) == CursorDirection.NEXT
          ? limit + 1
          : 2L * limit + 1;
    } else {
      return null;
    }
  }
}
