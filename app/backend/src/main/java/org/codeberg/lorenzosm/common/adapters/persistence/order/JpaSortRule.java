/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence.order;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;

public class JpaSortRule<T extends Comparable<T>> {

  private final Expression<? extends T> target;
  private final T cutoff;
  private final SortDirection sortDirection;
  private final CriteriaBuilder cb;

  private JpaSortRule(
      @Nonnull Expression<? extends T> target,
      @Nullable T cutoff,
      @Nonnull SortDirection sortDirection,
      @Nonnull CriteriaBuilder cb) {
    this.target = target;
    this.cutoff = cutoff;
    this.sortDirection = sortDirection;
    this.cb = cb;
  }

  public static <T extends Comparable<T>> @Nonnull JpaSortRule<T> of(
      @Nonnull Expression<? extends T> target,
      @Nullable T cutoff,
      @Nonnull SortDirection sortDirection,
      @Nonnull CriteriaBuilder cb) {
    return new JpaSortRule<>(target, cutoff, sortDirection, cb);
  }

  public @Nonnull JpaSortRule<T> reverse() {
    final SortDirection reverseDirection =
        switch (sortDirection) {
          case ASC -> SortDirection.DESC;
          case DESC -> SortDirection.ASC;
        };
    return new JpaSortRule<>(target, cutoff, reverseDirection, cb);
  }

  public @Nullable Predicate equalityPredicate() {
    if (cutoff == null) return null;
    return cb.equal(target, cutoff);
  }

  public @Nullable Predicate inequalityPredicate() {
    if (cutoff == null) return null;
    return switch (sortDirection) {
      case ASC -> cb.greaterThanOrEqualTo(target, cutoff);
      case DESC -> cb.lessThan(target, cutoff);
    };
  }

  public @Nonnull Order criteriaOrder() {
    return switch (sortDirection) {
      case ASC -> cb.asc(target);
      case DESC -> cb.desc(target);
    };
  }
}
