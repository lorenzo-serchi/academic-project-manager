/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/** Factory for optional fields. */
public final class OptionalField {

  private OptionalField() {
    // This utility class should not be instantiated
  }

  public static <T> @Nonnull NullableOptionalField<T> ofNullable(@Nullable T t) {
    return NullableOptionalField.of(t);
  }

  public static <T> @Nonnull NonNullableOptionalField<T> of(@Nonnull T t) {
    return NonNullableOptionalField.of(t);
  }
}
