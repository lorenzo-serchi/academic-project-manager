/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting;

import jakarta.annotation.Nonnull;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.SortField;

public final class JpaSortRules {

  private final List<JpaSortRule<?>> ruleList;
  private final CriteriaBuilder cb;
  private final Map<String, SortDirection> directionByName;

  private JpaSortRules(@Nonnull Builder builder) {
    ruleList = builder.ruleList;
    cb = builder.cb;
    directionByName = Map.copyOf(builder.directionByName);
  }

  public static @Nonnull JpaSortRules emptySortRules(@Nonnull CriteriaBuilder cb) {
    return new Builder(cb).build();
  }

  public static @Nonnull Builder newBuilder(@Nonnull CriteriaBuilder cb) {
    return new Builder(cb);
  }

  public @Nonnull Order[] asArray() {
    return ruleList.stream().map(JpaSortRule::criteriaOrder).toList().toArray(new Order[0]);
  }

  public @Nonnull List<Order> asList() {
    return ruleList.stream().map(JpaSortRule::criteriaOrder).toList();
  }

  public @Nonnull SortDirection getDirectionForId() {
    return getDirectionForFieldInternal(JpaSortRule.ID_FIELD_NAME);
  }

  public @Nonnull SortDirection getDirectionForSimilarity() {
    return getDirectionForFieldInternal(JpaSortRule.SIMILARITY_FIELD_NAME);
  }

  public <F extends Enum<F> & SortField> @Nonnull SortDirection getDirectionForField(
      @Nonnull F field) {
    return getDirectionForFieldInternal(field.toString());
  }

  public @Nonnull Predicate getCursorPredicate() {
    Predicate composedOrderPredicate = null;
    final List<Predicate> equalityPrefix = new ArrayList<>();
    for (JpaSortRule<?> sortRule : ruleList) {
      final Predicate rangeCondition = sortRule.inequalityPredicate();
      final Predicate cursorPredicate;
      if (rangeCondition != null) {
        cursorPredicate =
            equalityPrefix.isEmpty()
                ? rangeCondition
                : cb.and(cb.and(equalityPrefix), rangeCondition);
        equalityPrefix.add(sortRule.equalityPredicate());
        if (composedOrderPredicate == null) {
          composedOrderPredicate = cursorPredicate;
        } else {
          composedOrderPredicate = cb.or(composedOrderPredicate, cursorPredicate);
        }
      }
    }
    return composedOrderPredicate != null ? composedOrderPredicate : cb.conjunction();
  }

  public @Nonnull JpaSortRules reverse(@Nonnull CriteriaBuilder cb) {
    final var reversedOrder = new Builder(cb);
    for (JpaSortRule<?> order : this.ruleList) {
      reversedOrder.orderBy(order.reverse());
    }
    return reversedOrder.build();
  }

  private @Nonnull SortDirection getDirectionForFieldInternal(@Nonnull String fieldName) {
    final SortDirection direction = directionByName.get(fieldName);
    if (direction == null) {
      throw new NoSuchElementException("No direction found for identifier.");
    }
    return direction;
  }

  public static final class Builder {

    private final CriteriaBuilder cb;
    private final Map<String, SortDirection> directionByName = new HashMap<>();
    private List<JpaSortRule<?>> ruleList = new ArrayList<>();

    private Builder(@Nonnull CriteriaBuilder cb) {
      this.cb = cb;
    }

    public @Nonnull Builder orderBy(@Nonnull JpaSortRule<?> jpaSortRule) {
      this.ruleList.add(jpaSortRule);
      this.directionByName.put(jpaSortRule.fieldName(), jpaSortRule.sortDirection());
      return this;
    }

    public @Nonnull Builder orderBy(@Nonnull JpaSortRules jpaSortRules) {
      this.ruleList.addAll(jpaSortRules.ruleList);
      this.directionByName.putAll(jpaSortRules.directionByName);
      return this;
    }

    public @Nonnull Builder reverse() {
      final List<JpaSortRule<?>> reversedOrder = new ArrayList<>();
      for (JpaSortRule<?> order : this.ruleList) {
        reversedOrder.add(order.reverse());
      }
      this.ruleList = reversedOrder;
      return this;
    }

    public @Nonnull JpaSortRules build() {
      return new JpaSortRules(this);
    }
  }
}
