/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CursoredPage<T> {

  private final List<T> items;
  private final int count;
  private final BaseCursor<?> nextCursor;

  private CursoredPage(@Nonnull Builder<T> builder) {
    items = List.copyOf(builder.items);
    count = builder.count;
    nextCursor = builder.nextCursor;
  }

  public static <T> @Nonnull CursoredPage<T> emptyPage() {
    return new Builder<T>().build();
  }

  public static <T> @Nonnull Builder<T> newBuilder() {
    return new Builder<>();
  }

  public static <X, Y> @Nonnull CursoredPage<Y> mappingFrom(
      @Nonnull CursoredPage<X> other, @Nonnull Function<X, Y> itemMapper) {
    return new Builder<Y>()
        .items(other.items.stream().map(itemMapper).toList())
        .nextCursor(other.nextCursor)
        .build();
  }

  public <U> @Nonnull Set<U> getFieldSet(@Nonnull Function<T, U> fieldExtractor) {
    return items.stream().map(fieldExtractor).collect(Collectors.toSet());
  }

  public <U> @Nonnull Stream<U> getFieldStream(@Nonnull Function<T, U> fieldExtractor) {
    return items.stream().map(fieldExtractor);
  }

  public @Nonnull Stream<T> stream() {
    return items.stream();
  }

  public @Nonnull List<T> getItems() {
    return List.copyOf(items);
  }

  public int count() {
    return count;
  }

  public boolean hasNext() {
    return nextCursor != null;
  }

  public @Nullable BaseCursor<?> nextCursor() {
    return nextCursor;
  }

  public static class Builder<D1> {

    private List<D1> items = new ArrayList<>();
    private int count;
    private BaseCursor<?> nextCursor;

    private Builder() {}

    public Builder<D1> items(@Nonnull List<D1> items) {
      this.items = items;
      return this;
    }

    public Builder<D1> add(@Nonnull D1 item) {
      this.items.add(item);
      return this;
    }

    public Builder<D1> nextCursor(@Nullable BaseCursor<?> nextCursor) {
      this.nextCursor = nextCursor;
      return this;
    }

    public @Nonnull CursoredPage<D1> build() {
      this.count = items.size();
      return new CursoredPage<>(this);
    }
  }
}
