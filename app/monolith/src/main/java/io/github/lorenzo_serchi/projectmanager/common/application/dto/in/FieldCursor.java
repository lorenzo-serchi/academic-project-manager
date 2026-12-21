/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.dto.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;

public record FieldCursor<T>(@Nonnull T cutoff, @Nonnull SortDirection direction) {
  public FieldCursor {
    Objects.requireNonNull(direction);
  }

  public static <T> @Nullable FieldCursor<T> ofNullable(
      @Nullable T cutoff, @Nullable SortDirection direction) {
    if (cutoff == null || direction == null) {
      return null;
    }
    return new FieldCursor<>(cutoff, direction);
  }

  public static <T> @Nonnull FieldCursor<T> of(
      @Nonnull T cutoff, @Nonnull SortDirection direction) {
    return new FieldCursor<>(Objects.requireNonNull(cutoff), direction);
  }
}
