/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * Allows preserving nullness (i.e., do not update) in update semantics.
 *
 * @param <T> updated value for type {@code T}.
 */
public class NullableUpdate<T> {

  private final T value;

  private NullableUpdate(@Nullable T value) {
    this.value = value;
  }

  public static <T> @Nonnull NullableUpdate<T> of(@Nullable T value) {
    return new NullableUpdate<>(value);
  }

  public @Nullable T get() {
    return value;
  }
}
