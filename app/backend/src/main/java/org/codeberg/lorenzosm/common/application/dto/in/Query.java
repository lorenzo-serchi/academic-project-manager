/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination.CursorDirection;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.TrueSpec;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;

public final class Query<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

  private final Pagination<E, C> pagination;
  private final Specification<E> filters;
  private final SortRules<E> sortRules;
  private final FieldInclusions<E> fieldInclusions;
  private final String textSearchQuery;

  private Query(@Nonnull Builder<E, C> builder) {
    pagination =
        Pagination.newBuilder(builder.cursor)
            .cursorDirection(builder.cursorDirection)
            .limit(builder.limit)
            .build();
    filters = builder.filters;
    sortRules = builder.sortRules;
    fieldInclusions = builder.fieldInclusions;
    textSearchQuery = builder.textSearchQuery;
  }

  public static <E extends AbstractBaseEntity, C extends BaseCursor<E>> Builder<E, C> newBuilder(
      @Nonnull Query<E, C> other) {
    final Builder<E, C> builder = new Builder<>(other.cursor());
    builder.cursorDirection = other.cursorDirection();
    builder.limit = other.limit();
    builder.filters = other.filters();
    builder.sortRulesBuilder =
        other.sortRules() != null ? SortRules.newBuilder(other.sortRules) : SortRules.newBuilder();
    builder.fieldInclusions = other.fieldInclusions();
    builder.textSearchQuery = other.textSearchQuery();
    return builder;
  }

  public static <E extends AbstractBaseEntity, C extends BaseCursor<E>> Builder<E, C> newBuilder(
      @Nonnull C cursor) {
    return new Builder<>(cursor);
  }

  public static <E extends AbstractBaseEntity, C extends BaseCursor<E>> Builder<E, C> newBuilder(
      @Nonnull Pagination<E, C> pagination) {
    return new Builder<>(pagination);
  }

  public @Nonnull C cursor() {
    return pagination.cursor();
  }

  public @Nonnull CursorDirection cursorDirection() {
    return pagination.cursorDirection();
  }

  public @Nonnull Long limit() {
    return pagination.limit();
  }

  public @Nonnull Specification<E> filters() {
    return filters;
  }

  public @Nullable SortRules<E> sortRules() {
    return sortRules;
  }

  public @Nonnull FieldInclusions<E> fieldInclusions() {
    return fieldInclusions;
  }

  public @Nullable String textSearchQuery() {
    return pagination.cursor().getTextSearchQuery() != null
        ? pagination.cursor().getTextSearchQuery()
        : textSearchQuery;
  }

  public static class Builder<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

    private final C cursor;
    private CursorDirection cursorDirection = CursorDirection.NEXT;
    private Long limit = Pagination.DEFAULT_LIMIT;
    private Specification<E> filters = TrueSpec.instance();
    private SortRules<E> sortRules;
    private SortRules.Builder<E> sortRulesBuilder = SortRules.newBuilder();
    private FieldInclusions<E> fieldInclusions = FieldInclusions.emptyInclusions();
    private String textSearchQuery;

    private Builder(@Nonnull C cursor) {
      this.cursor = cursor;
    }

    private Builder(@Nonnull Pagination<E, C> pagination) {
      this.cursor = pagination.cursor();
      this.cursorDirection = pagination.cursorDirection();
      this.limit = pagination.limit();
    }

    public Builder<E, C> cursorDirection(@Nullable CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
      return this;
    }

    public Builder<E, C> limit(@Nullable Long limit) {
      this.limit = limit;
      return this;
    }

    public Builder<E, C> limit(@Nullable Integer limit) {
      this.limit = limit != null ? Long.valueOf(limit) : null;
      return this;
    }

    /**
     * Adds the given filter in logical AND to any existing one. If no filter was previously
     * specified, it adds it in logical AND to a {@link TrueSpec}.
     */
    public Builder<E, C> filter(@Nonnull Specification<E> filter) {
      this.filters = filters.and(filter);
      return this;
    }

    public Builder<E, C> sortBy(@Nonnull SortRule<E> sortRule) {
      this.sortRulesBuilder.rule(sortRule);
      return this;
    }

    public Builder<E, C> sortBy(@Nonnull SortRules<E> sortRules) {
      this.sortRulesBuilder.rules(sortRules);
      return this;
    }

    public Builder<E, C> fieldInclusions(@Nonnull FieldInclusions<E> fieldInclusions) {
      this.fieldInclusions = fieldInclusions;
      return this;
    }

    public Builder<E, C> textSearchQuery(@Nonnull String textSearchQuery) {
      this.textSearchQuery = textSearchQuery;
      return this;
    }

    public Query<E, C> build() {
      this.sortRules = sortRulesBuilder.build();
      return new Query<>(this);
    }
  }
}
