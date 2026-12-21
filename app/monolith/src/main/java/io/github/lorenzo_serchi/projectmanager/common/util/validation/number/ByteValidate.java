/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.number;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public class ByteValidate extends AbstractComparableValidate<Byte> implements NumberValidate<Byte> {

  protected ByteValidate(@Nonnull Byte target, @Nullable String targetName) {
    super(target, targetName);
  }

  @Override
  public @Nonnull <N1 extends Number, N2 extends Number> Validation<Byte> isBetweenInclusive(
      @Nonnull N1 min, @Nonnull N2 max) {
    return super.isBetweenInclusive(min.byteValue(), max.byteValue());
  }

  @Override
  public @Nonnull Validation<Byte> isPositiveOrZero() {
    return super.isGreaterThanOrEqualTo((byte) 0);
  }

  @Override
  public @Nonnull Validation<Byte> isPositive() {
    return super.isGreaterThan((byte) 0);
  }
}
