/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;
import java.util.Objects;

/**
 * Allows preserving nullness (i.e., do not update) in update semantics.
 *
 * @param <T> updated value for type {@code T}.
 */
public class NonNullableUpdate<T> {
  private final T value;

  private NonNullableUpdate(@Nonnull T value) {
    this.value = value;
  }

  public static <T> @Nonnull NonNullableUpdate<T> of(@Nonnull T value) {
    return new NonNullableUpdate<>(Objects.requireNonNull(value));
  }

  public @Nonnull T get() {
    return value;
  }
}
