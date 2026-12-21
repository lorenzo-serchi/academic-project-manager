/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.dto.in;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;

public abstract class ListQuery<
    E extends BaseEntity<?>, F extends ListOptionalField, C extends BaseCursor<?>> {
  private final CursorPagination<C> pagination;
  private final Specification<E> filters;
  private final List<SortRule> sortRules;
  private final Set<F> fieldsToInclude;
  private final String textSearchQuery;

  protected <B extends Builder<B, E, F, C>> ListQuery(@Nonnull Builder<B, E, F, C> builder) {
    pagination =
        CursorPagination.newBuilder(builder.cursor)
            .cursorDirection(builder.cursorDirection)
            .limit(builder.limit)
            .build();
    filters = Objects.requireNonNull(builder.filters);
    sortRules = List.copyOf(builder.sortRules);
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    textSearchQuery = builder.textSearchQuery;
  }

  protected static <
          B extends Builder<B, E, F, C>,
          E extends BaseEntity<?>,
          F extends ListOptionalField,
          C extends BaseCursor<?>>
      void copyFields(@Nonnull Builder<B, E, F, C> builder, @Nonnull ListQuery<E, F, C> that) {
    builder.cursorDirection = that.cursorDirection();
    builder.limit = that.limit();
    builder.filters = that.filters();
    builder.sortRules = that.sortRules;
    builder.fieldsToInclude = that.fieldsToInclude();
    builder.textSearchQuery = that.textSearchQuery();
  }

  public @Nonnull C cursor() {
    return pagination.cursor();
  }

  public @Nonnull CursorDirection cursorDirection() {
    return pagination.cursorDirection();
  }

  public int limit() {
    return pagination.limit();
  }

  public @Nonnull Specification<E> filters() {
    return filters;
  }

  public @Nonnull List<SortRule> sortRules() {
    return sortRules;
  }

  public @Nonnull Set<F> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable String textSearchQuery() {
    return textSearchQuery;
  }

  public abstract static class Builder<
      B extends Builder<B, E, F, C>,
      E extends BaseEntity<?>,
      F extends ListOptionalField,
      C extends BaseCursor<?>> {

    private final C cursor;
    private CursorDirection cursorDirection = QueryRepository.DEFAULT_CURSOR_DIRECTION;
    private int limit = QueryRepository.DEFAULT_LIMIT;
    private Specification<E> filters = TrueSpec.instance();
    private List<SortRule> sortRules = new ArrayList<>();
    private Set<F> fieldsToInclude = emptySet();
    private String textSearchQuery;

    protected Builder(@Nonnull C cursor) {
      this.cursor = cursor;
    }

    protected Builder(@Nonnull CursorPagination<C> pagination) {
      this.cursor = pagination.cursor();
      this.cursorDirection = pagination.cursorDirection();
      this.limit = pagination.limit();
    }

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B cursorDirection(@Nullable CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
      return self();
    }

    public B limit(int limit) {
      this.limit = limit;
      return self();
    }

    /** Sets the filter, overriding any previously defined one. */
    public B filterBy(@Nonnull Specification<E> filter) {
      this.filters = filter;
      return self();
    }

    /** Adds the given filter in logical AND to any existing one. */
    public B andFilterBy(@Nonnull Specification<E> filter) {
      if (this.filters != null) {
        this.filters = filters.and(filter);
      } else {
        this.filters = filter;
      }
      return self();
    }

    /** Adds the given filter in logical OR to any existing one. */
    public B orFilterBy(@Nonnull Specification<E> filter) {
      if (this.filters != null) {
        this.filters = filters.or(filter);
      } else {
        this.filters = filter;
      }
      return self();
    }

    public B sortBy(@Nonnull SortRule sortRule) {
      this.sortRules.add(sortRule);
      return self();
    }

    public B sortBy(@Nonnull List<? extends SortRule> sortRules) {
      this.sortRules.addAll(sortRules);
      return self();
    }

    public B fieldsToInclude(@Nonnull Set<F> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return self();
    }

    public B textSearchQuery(@Nonnull String textSearchQuery) {
      this.textSearchQuery = textSearchQuery;
      return self();
    }
  }
}
