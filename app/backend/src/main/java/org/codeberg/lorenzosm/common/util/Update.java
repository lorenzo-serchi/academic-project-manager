/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;

/**
 * Allows preserving nullness in update semantics.
 *
 * @param <T> updated value for type {@code T}.
 */
public class Update<T> {

  private final T value;

  private Update(@Nullable T value) {
    this.value = value;
  }

  public static <T> Update<T> of(@Nonnull T value) {
    return new Update<>(Objects.requireNonNull(value));
  }

  public static <T> Update<T> ofNullable(@Nullable T value) {
    return new Update<>(value);
  }

  public @Nonnull T getNonNull() {
    return Objects.requireNonNull(value);
  }

  public @Nullable T get() {
    return value;
  }
}
