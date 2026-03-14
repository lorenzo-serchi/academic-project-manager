/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence.order;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class JpaSortRules {

  private final List<JpaSortRule<?>> orderList;
  private final CriteriaBuilder cb;

  private JpaSortRules(@Nonnull Builder builder) {
    orderList = builder.orderList;
    cb = builder.cb;
  }

  public static @Nonnull Builder newBuilder(@Nonnull CriteriaBuilder cb) {
    return new Builder(cb);
  }

  public @Nonnull List<Order> orderList() {
    return orderList.stream().map(JpaSortRule::criteriaOrder).toList();
  }

  public @Nonnull Predicate orderPredicate() {
    if (!orderList.isEmpty()) {
      Predicate tmpPredicate = null;
      final List<Predicate> equalityPredicates = new ArrayList<>();
      for (JpaSortRule<?> order : orderList) {
        final Predicate inequalityPredicate = order.inequalityPredicate();
        if (inequalityPredicate != null) {
          final Predicate predicate = cb.and(cb.and(equalityPredicates), inequalityPredicate);
          equalityPredicates.add(order.equalityPredicate());
          if (tmpPredicate == null) {
            tmpPredicate = predicate;
          } else {
            tmpPredicate = cb.or(tmpPredicate, predicate);
          }
        }
      }
      if (tmpPredicate == null) return cb.conjunction();
      else return tmpPredicate;
    } else {
      return cb.conjunction();
    }
  }

  public @Nonnull JpaSortRules reverse(@Nonnull CriteriaBuilder cb) {
    final var reversedOrder = new Builder(cb);
    for (JpaSortRule<?> order : this.orderList) {
      reversedOrder.orderBy(order.reverse());
    }
    return reversedOrder.build();
  }

  public static final class Builder {

    private final CriteriaBuilder cb;
    private List<JpaSortRule<?>> orderList;

    private Builder(@Nonnull CriteriaBuilder cb) {
      this.orderList = new ArrayList<>();
      this.cb = cb;
    }

    public @Nonnull Builder orderBy(@Nonnull JpaSortRule<?> order) {
      this.orderList.add(order);
      return this;
    }

    public @Nonnull Builder reverse() {
      final List<JpaSortRule<?>> reversedOrder = new ArrayList<>();
      for (JpaSortRule<?> order : this.orderList) {
        reversedOrder.add(order.reverse());
      }
      this.orderList = reversedOrder;
      return this;
    }

    public @Nonnull JpaSortRules build() {
      return new JpaSortRules(this);
    }
  }
}
