/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.Cursor;

public class Pagination {

  private final Cursor cursor;
  private final CursorDirection cursorDirection;
  private final Long limit;

  public enum CursorDirection{
    NEXT,
    PREV
  }

  private Pagination(@Nonnull Builder builder) {
    cursor = builder.cursor;
    cursorDirection = Objects.requireNonNull(builder.cursorDirection);
    limit = builder.limit;
    if (limit != null && limit < 0) {
      throw new IllegalArgumentException("Limit must be greater than or equal to zero");
    }
  }

  public static Builder newBuilder(@Nonnull CursorDirection cursorDirection) {
    return new Builder(cursorDirection);
  }

  public @Nullable Cursor cursor() {
    return cursor;
  }

  public @Nonnull CursorDirection cursorDirection() {
    return cursorDirection;
  }

  public @Nullable Long limit() {
    return limit;
  }

  public static final class Builder {

    private Cursor cursor;
    private CursorDirection cursorDirection;
    private Long limit;

    private Builder(@Nonnull CursorDirection cursorDirection) {
      this.cursorDirection = cursorDirection;
    }

    public Builder cursor(@Nullable Cursor cursor) {
      this.cursor = cursor;
      return this;
    }

    public Builder limit(@Nullable Long limit) {
      this.limit = limit;
      return this;
    }

    public Pagination build() {
      return new Pagination(this);
    }
  }
}
