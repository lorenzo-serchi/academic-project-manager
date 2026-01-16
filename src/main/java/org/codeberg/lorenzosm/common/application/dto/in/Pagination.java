/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.pagination.Cursor;

public class Pagination {

  public static final long DEFAULT_LIMIT = 20L;
  public static final long MAX_LIMIT = 50L;

  private final Cursor cursor;
  private final CursorDirection cursorDirection;
  private final Long limit;

  private Pagination(@Nonnull Builder builder) {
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

  public static Builder newBuilder(@Nonnull CursorDirection cursorDirection) {
    return new Builder(cursorDirection);
  }

  public @Nonnull Cursor cursor() {
    return cursor;
  }

  public @Nonnull CursorDirection cursorDirection() {
    return cursorDirection;
  }

  public @Nonnull Long limit() {
    return limit;
  }

  public enum CursorDirection {
    NEXT,
    PREV
  }

  public static final class Builder {

    private final CursorDirection cursorDirection;
    private Cursor cursor = Cursor.DEFAULT_CURSOR;
    private Long limit = DEFAULT_LIMIT;

    private Builder(@Nonnull CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
    }

    public Builder cursor(@Nonnull Cursor cursor) {
      this.cursor = cursor;
      return this;
    }

    public Builder limit(@Nonnull Long limit) {
      this.limit = limit;
      return this;
    }

    public Pagination build() {
      return new Pagination(this);
    }
  }
}
