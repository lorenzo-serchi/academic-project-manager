/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.dto.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;

public class CursorPagination<C extends BaseCursor<?>> {

  private final C cursor;
  private final CursorDirection cursorDirection;
  private final int limit;

  private CursorPagination(@Nonnull Builder<C> builder) {
    cursor = Objects.requireNonNull(builder.cursor);
    cursorDirection = Objects.requireNonNull(builder.cursorDirection);
    limit = Validate.that(builder.limit).isBetweenInclusive(0, QueryRepository.MAX_LIMIT).get();
  }

  public static <C extends BaseCursor<?>> @Nonnull Builder<C> newBuilder(@Nonnull C cursor) {
    return new Builder<>(cursor);
  }

  public static <C extends BaseCursor<?>> @Nonnull CursorPagination<C> copyOf(
      @Nonnull CursorPagination<C> pagination) {
    return CursorPagination.newBuilder(pagination.cursor())
        .cursorDirection(pagination.cursorDirection())
        .limit(pagination.limit())
        .build();
  }

  public @Nonnull C cursor() {
    return cursor;
  }

  public @Nonnull CursorDirection cursorDirection() {
    return cursorDirection;
  }

  public int limit() {
    return Math.max(0, limit);
  }

  public enum CursorDirection {
    NEXT,
    PREV
  }

  public static final class Builder<C extends BaseCursor<?>> {

    private final C cursor;
    private CursorDirection cursorDirection = QueryRepository.DEFAULT_CURSOR_DIRECTION;
    private int limit = QueryRepository.DEFAULT_LIMIT;

    private Builder(@Nonnull C cursor) {
      this.cursor = cursor;
    }

    public Builder<C> cursorDirection(@Nonnull CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
      return this;
    }

    public Builder<C> limit(int limit) {
      this.limit = limit;
      return this;
    }

    public @Nonnull CursorPagination<C> build() {
      return new CursorPagination<>(this);
    }
  }
}
