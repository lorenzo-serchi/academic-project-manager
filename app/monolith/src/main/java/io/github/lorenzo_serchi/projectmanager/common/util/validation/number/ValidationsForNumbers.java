/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.number;

import jakarta.annotation.Nonnull;
import java.util.Objects;

public final class ValidationsForNumbers {

  private ValidationsForNumbers() {
    // This utility class should not be instantiated
  }

  public static @Nonnull IntegerValidate assertThat(int value) {
    return new IntegerValidate(value, null);
  }

  public static @Nonnull IntegerValidate assertThat(int value, @Nonnull String valueName) {
    return new IntegerValidate(value, Objects.requireNonNull(valueName));
  }

  public static @Nonnull ByteValidate assertThat(byte value) {
    return new ByteValidate(value, null);
  }

  public static @Nonnull ByteValidate assertThat(byte value, @Nonnull String valueName) {
    return new ByteValidate(value, Objects.requireNonNull(valueName));
  }
}
