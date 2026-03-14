/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;

public class Pagination<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

  public static final long DEFAULT_LIMIT = 20L;
  public static final long MAX_LIMIT = 50L;

  private final C cursor;
  private final CursorDirection cursorDirection;
  private final Long limit;

  private Pagination(@Nonnull Builder<E, C> builder) {
    cursor = Objects.requireNonNull(builder.cursor);
    cursorDirection = Objects.requireNonNull(builder.cursorDirection);
    limit = Objects.requireNonNull(builder.limit);
    if (limit < 0) {
      throw new IllegalArgumentException("Limit must be greater than or equal to zero");
    }
    if (limit > MAX_LIMIT) {
      throw new IllegalArgumentException("Limit cannot exceed: " + MAX_LIMIT);
    }
  }

  public static <E extends AbstractBaseEntity, C extends BaseCursor<E>>
      @Nonnull Builder<E, C> newBuilder(@Nonnull C cursor) {
    return new Builder<>(cursor);
  }

  public static <E extends AbstractBaseEntity, C extends BaseCursor<E>>
      @Nonnull Pagination<E, C> copyOf(@Nonnull Pagination<E, C> pagination) {
    return Pagination.newBuilder(pagination.cursor())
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

  public @Nonnull Long limit() {
    return Math.max(0L, limit);
  }

  public enum CursorDirection {
    NEXT,
    PREV
  }

  public static final class Builder<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

    private final C cursor;
    private CursorDirection cursorDirection;
    private Long limit = DEFAULT_LIMIT;

    private Builder(@Nonnull C cursor) {
      this.cursor = cursor;
    }

    public Builder<E, C> cursorDirection(@Nonnull CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
      return this;
    }

    public Builder<E, C> limit(@Nonnull Long limit) {
      this.limit = limit;
      return this;
    }

    public Pagination<E, C> build() {
      return new Pagination<>(this);
    }
  }
}
