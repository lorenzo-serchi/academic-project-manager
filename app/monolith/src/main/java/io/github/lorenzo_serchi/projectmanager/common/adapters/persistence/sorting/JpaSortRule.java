/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.FieldSortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;

public class JpaSortRule<T extends Comparable<T>> {

  public static final String ID_FIELD_NAME = "id";
  public static final String SIMILARITY_FIELD_NAME = "similarity";
  private final String fieldName;
  private final Expression<? extends T> target;
  private final T cutoff;
  private final SortDirection sortDirection;
  private final CriteriaBuilder cb;

  private JpaSortRule(
      @Nonnull String fieldName,
      @Nonnull Expression<? extends T> target,
      @Nullable T cutoff,
      @Nonnull SortDirection sortDirection,
      @Nonnull CriteriaBuilder cb) {
    this.fieldName = Objects.requireNonNull(fieldName);
    this.target = Objects.requireNonNull(target);
    this.cutoff = cutoff;
    this.sortDirection = Objects.requireNonNull(sortDirection);
    this.cb = Objects.requireNonNull(cb);
  }

  private JpaSortRule(
      @Nonnull Expression<? extends T> target,
      @Nullable FieldCursor<T> fieldCursor,
      @Nonnull FieldSortRule sortRule,
      @Nonnull CriteriaBuilder cb) {
    this(
        sortRule.sortField().toString(),
        target,
        // FIXME [maintainability] [dry] duplicate logic
        fieldCursor == null ? null : fieldCursor.cutoff(),
        fieldCursor == null ? sortRule.sortDirection() : fieldCursor.direction(),
        cb);
  }

  /** If present, the field cursor's sort direction overrides the provided sort direction. */
  public static <T extends Comparable<T>> @Nonnull JpaSortRule<T> of(
      @Nonnull Expression<? extends T> target,
      @Nullable FieldCursor<T> fieldCursor,
      @Nonnull FieldSortRule sortRule,
      @Nonnull CriteriaBuilder cb) {
    return new JpaSortRule<>(target, fieldCursor, sortRule, cb);
  }

  public static <I extends Comparable<I>> @Nonnull JpaSortRule<I> ofId(
      @Nonnull Expression<I> target,
      @Nonnull FieldCursor<I> fieldCursor,
      @Nonnull CriteriaBuilder cb) {
    return new JpaSortRule<>(
        ID_FIELD_NAME, target, fieldCursor.cutoff(), fieldCursor.direction(), cb);
  }

  public static @Nonnull JpaSortRule<Double> ofSimilarity(
      @Nonnull Expression<Double> target,
      @Nullable FieldCursor<Double> fieldCursor,
      @Nonnull TextSearchRelevanceSortRule sortRule,
      @Nonnull CriteriaBuilder cb) {
    return new JpaSortRule<>(
        SIMILARITY_FIELD_NAME,
        target,
        // FIXME [maintainability] [dry] duplicate logic
        fieldCursor == null ? null : fieldCursor.cutoff(),
        fieldCursor == null ? sortRule.sortDirection() : fieldCursor.direction(),
        cb);
  }

  public @Nonnull JpaSortRule<T> reverse() {
    final SortDirection reverseDirection =
        switch (sortDirection) {
          case ASC -> SortDirection.DESC;
          case DESC -> SortDirection.ASC;
        };
    return new JpaSortRule<>(fieldName, target, cutoff, reverseDirection, cb);
  }

  public @Nonnull String fieldName() {
    return fieldName;
  }

  public @Nonnull SortDirection sortDirection() {
    return sortDirection;
  }

  public @Nullable Predicate equalityPredicate() {
    if (cutoff == null) return null;
    return cb.equal(target, cutoff);
  }

  /**
   * Obtain an inequality predicate based on the sort rule's direction and cutoff. If no cutoff is
   * set, {@code null} is returned.
   */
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
