/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public class Validation<V> {
  private final V value;
  private final Supplier<? extends RuntimeException> exceptionSupplier;

  private Validation(
      @Nonnull V value, @Nullable Supplier<? extends RuntimeException> exceptionSupplier) {
    this.value = Objects.requireNonNull(value);
    this.exceptionSupplier = exceptionSupplier;
  }

  public static <V> @Nonnull Validation<V> ofSuccess(@Nonnull V value) {
    return new Validation<>(Objects.requireNonNull(value), null);
  }

  public static <V> @Nonnull Validation<V> ofFailure(
      @Nonnull V value, @Nonnull Supplier<IllegalArgumentException> exceptionSupplier) {
    return new Validation<>(value, exceptionSupplier);
  }

  /**
   * Returns the target of the validation on success, else throws an {@code
   * IllegalArgumentException}.
   */
  public @Nonnull V get() {
    if (success()) {
      return value;
    } else {
      throw exceptionSupplier.get();
    }
  }

  /** Returns the target of the validation on success, else throws the provided exception. */
  public @Nonnull V orElseThrow(@Nonnull Supplier<RuntimeException> exceptionSupplier) {
    if (success()) {
      return value;
    } else {
      throw exceptionSupplier.get();
    }
  }

  /** Returns the target of the validation on success, else throws the provided exception. */
  public @Nonnull V orElseThrow(@Nonnull Function<V, RuntimeException> exceptionSupplier) {
    if (success()) {
      return value;
    } else {
      throw exceptionSupplier.apply(value);
    }
  }

  private boolean success() {
    return exceptionSupplier == null;
  }
}
