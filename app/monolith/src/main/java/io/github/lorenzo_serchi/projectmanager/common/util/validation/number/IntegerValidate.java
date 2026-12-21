/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.number;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public class IntegerValidate extends AbstractComparableValidate<Integer>
    implements NumberValidate<Integer> {

  IntegerValidate(int target, @Nullable String valueName) {
    super(target, valueName);
  }

  @Override
  public @Nonnull <N1 extends Number, N2 extends Number> Validation<Integer> isBetweenInclusive(
      @Nonnull N1 min, @Nonnull N2 max) {
    return super.isBetweenInclusive(min.intValue(), max.intValue());
  }

  @Override
  public @Nonnull Validation<Integer> isPositiveOrZero() {
    return super.isGreaterThanOrEqualTo(0);
  }

  @Override
  public @Nonnull Validation<Integer> isPositive() {
    return super.isGreaterThan(0);
  }
}
