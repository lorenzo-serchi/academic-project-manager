/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.ChainedSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public abstract class JpaBaseSortRuleMapper<E extends AbstractBaseEntity> {

  public @Nonnull List<Order> toCriteriaOrder(
      @Nonnull SortRule<E> sortRule,
      @Nonnull Root<E> entity,
      @Nonnull CriteriaBuilder cb) {
    return toCriteriaOrder(new ArrayList<>(), sortRule, entity, cb);
  }

  private @Nonnull List<Order> toCriteriaOrder(
      @Nonnull List<Order> criteriaOrder,
      @Nonnull SortRule<E> sortRule,
      @Nonnull Root<E> entity,
      @Nonnull CriteriaBuilder cb) {
    return switch (sortRule) {
      case ChainedSortRule<E>(SortRule<E> first, SortRule<E> second) -> {
        final List<Order> order1 = toCriteriaOrder(criteriaOrder, first, entity, cb);
        criteriaOrder.addAll(order1);
        final List<Order> order2 = toCriteriaOrder(criteriaOrder, second, entity, cb);
        criteriaOrder.addAll(order2);
        yield criteriaOrder;
      }
      case SingletonSortRule<E> singletonSortRule -> {
        final Expression<?> sortTarget = getSortTarget(singletonSortRule, entity);
        final Order order = getCriteriaOrder(sortTarget, singletonSortRule.sortDirection(), cb);
        yield List.of(order);
      }
    };
  }

  private @Nonnull Order getCriteriaOrder(
      @Nonnull Expression<?> sortTarget,
      @Nonnull SortDirection sortDirection,
      @Nonnull CriteriaBuilder cb) {
    return switch (sortDirection) {
      case ASC -> cb.asc(sortTarget);
      case DESC -> cb.desc(sortTarget);
    };
  }

  protected abstract @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<E> singletonSortRule,
      @Nonnull Root<E> entity);
}
