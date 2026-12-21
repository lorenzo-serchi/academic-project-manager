/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.collection;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.Set;

public final class ValidationForCollections {

  private ValidationForCollections() {
    // This utility class should not be instantiated
  }

  public static <S extends Set<E>, E> @Nonnull SetValidate<E> assertThat(
      @Nonnull S value, @Nonnull String valueName) {
    return new SetValidate<>(value, Objects.requireNonNull(valueName));
  }

  public static <S extends Set<E>, E> @Nonnull SetValidate<E> assertThat(@Nonnull S value) {
    return new SetValidate<>(value, null);
  }
}
