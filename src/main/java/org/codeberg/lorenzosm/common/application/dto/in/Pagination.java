/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.util.Cursor;

public class Pagination {

  private final Cursor cursor;
  private final Long limit;

  private Pagination(@Nonnull Builder builder) {
    cursor = builder.cursor;
    limit = builder.limit;
    if (limit != null && limit < 0) {
      throw new IllegalArgumentException("Limit must be greater than or equal to zero");
    }
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nullable Cursor cursor() {
    return cursor;
  }

  public @Nullable Long limit() {
    return limit;
  }

  public static final class Builder {

    private Cursor cursor;
    private Long limit;

    private Builder() {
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
