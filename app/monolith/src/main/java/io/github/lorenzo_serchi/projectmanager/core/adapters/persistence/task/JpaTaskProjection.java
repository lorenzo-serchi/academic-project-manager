/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;

public final class JpaTaskProjection extends JpaAbstractBaseProjection {

  private final String textSearchQuery;

  private <B extends Builder<B>> JpaTaskProjection(@Nonnull Builder<B> builder) {
    super(builder);
    this.textSearchQuery = builder.textSearchQuery;
  }

  static <B extends Builder<B>> Builder<B> newBuilder(@Nullable String textSearchQuery) {
    return new Builder<>(textSearchQuery);
  }

  public @Nullable String getTextSearchQuery() {
    return textSearchQuery;
  }

  public static class Builder<B extends Builder<B>> extends JpaAbstractBaseProjection.Builder<B> {
    private final String textSearchQuery;

    private Builder(@Nullable String textSearchQuery) {
      this.textSearchQuery = textSearchQuery;
    }

    public @Nonnull JpaTaskProjection build() {
      return new JpaTaskProjection(this);
    }
  }
}
