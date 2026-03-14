/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util.pagination;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CursoredPage<D> {

  private final List<D> data;
  private final int count;
  private final BaseCursor<?> nextCursor;

  private CursoredPage(Builder<D> builder) {
    data = List.copyOf(builder.data);
    count = builder.count;
    nextCursor = builder.nextCursor;
  }

  public static <D1> CursoredPage<D1> emptyPage() {
    return new Builder<D1>().build();
  }

  public static <D1> Builder<D1> newBuilder() {
    return new Builder<>();
  }

  public List<D> getData() {
    return List.copyOf(data);
  }

  public int count() {
    return count;
  }

  public @Nullable BaseCursor<?> nextCursor() {
    return nextCursor;
  }

  public static class Builder<D1> {

    private List<D1> data = new ArrayList<>();
    private int count;
    private BaseCursor<?> nextCursor;

    private Builder() {}

    public Builder<D1> data(List<D1> data) {
      this.data = data;
      return this;
    }

    public Builder<D1> nextCursor(@Nullable BaseCursor<?> nextCursor) {
      this.nextCursor = nextCursor;
      return this;
    }

    public CursoredPage<D1> build() {
      this.count = data.size();
      return new CursoredPage<>(this);
    }
  }
}
