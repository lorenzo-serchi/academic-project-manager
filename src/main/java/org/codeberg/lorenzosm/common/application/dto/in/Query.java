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
import org.codeberg.lorenzosm.common.util.pagination.Cursor;

public final class Query<E extends AbstractBaseEntity> {

  private final Pagination pagination;
  private final Specification<E> filters;
  private final SortRule<E> sortRule;
  private final FieldInclusions<E> fieldInclusions;

  private Query(@Nonnull Builder<E> builder) {
    pagination =
        Pagination.newBuilder(builder.cursorDirection)
            .cursor(builder.cursor)
            .limit(builder.limit)
            .build();
    filters = builder.filters;
    sortRule = builder.sortRule;
    fieldInclusions = builder.fieldInclusions;
  }

  public static <E extends AbstractBaseEntity> Builder<E> newBuilder(@Nonnull Query<E> other) {
    final Builder<E> builder = new Builder<>();
    builder.cursor = other.cursor();
    builder.cursorDirection = other.cursorDirection();
    builder.limit = other.limit();
    builder.filters = other.filters();
    builder.sortRule = other.sortRule();
    builder.fieldInclusions = other.fieldInclusions();
    return builder;
  }

  public static <E extends AbstractBaseEntity> Query<E> with(@Nonnull Specification<E> filters) {
    return new Builder<E>().filter(filters).build();
  }

  public static <E extends AbstractBaseEntity> Query<E> emptyQuery() {
    return new Builder<E>().build();
  }

  public static <E extends AbstractBaseEntity> Builder<E> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull Cursor cursor() {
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

  public @Nullable SortRule<E> sortRule() {
    return sortRule;
  }

  public @Nonnull FieldInclusions<E> fieldInclusions() {
    return fieldInclusions;
  }

  public static class Builder<E extends AbstractBaseEntity> {

    private Cursor cursor = Cursor.DEFAULT_CURSOR;
    private CursorDirection cursorDirection = CursorDirection.NEXT;
    private Long limit = Pagination.DEFAULT_LIMIT;
    private Specification<E> filters = TrueSpec.instance();
    private SortRule<E> sortRule;
    private FieldInclusions<E> fieldInclusions = FieldInclusions.emptyInclusions();

    private Builder() {}

    public Builder<E> pagination(@Nonnull Pagination pagination) {
      this.cursor = pagination.cursor();
      this.cursorDirection = pagination.cursorDirection();
      this.limit = pagination.limit();
      return this;
    }

    public Builder<E> cursor(@Nullable Cursor cursor) {
      this.cursor = cursor;
      return this;
    }

    public Builder<E> cursorDirection(@Nullable CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
      return this;
    }

    public Builder<E> limit(@Nullable Long limit) {
      this.limit = limit;
      return this;
    }

    public Builder<E> limit(@Nullable Integer limit) {
      this.limit = limit != null ? Long.valueOf(limit) : null;
      return this;
    }

    /**
     * Adds the given filter in logical AND to any existing one. If no filter was previously
     * specified, it adds it in logical AND to a {@link TrueSpec}.
     */
    public Builder<E> filter(@Nonnull Specification<E> filter) {
      this.filters = filters.and(filter);
      return this;
    }

    public Builder<E> sortBy(@Nonnull SortRule<E> sortRule) {
      if (this.sortRule == null) {
        this.sortRule = sortRule;
      } else {
        this.sortRule.then(sortRule);
      }
      return this;
    }

    public Builder<E> fieldInclusions(@Nonnull FieldInclusions<E> fieldInclusions) {
      this.fieldInclusions = fieldInclusions;
      return this;
    }

    public Query<E> build() {
      return new Query<>(this);
    }
  }
}
