/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.number;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public interface NumberValidate<N extends Number> {

  /** Validate that the current target is greater than or equal to {@code value}. */
  @Nonnull
  Validation<N> isGreaterThanOrEqualTo(@Nonnull N value);

  /** Validate that the current target is strictly greater than or equal to {@code value}. */
  @Nonnull
  Validation<N> isGreaterThan(@Nonnull N value);

  /** Validate that the current target is strictly less that {@code value}. */
  @Nonnull
  Validation<N> isLessThan(@Nonnull N value);

  /** Validate that the current target is in the specified inclusive range */
  <N1 extends Number, N2 extends Number> @Nonnull Validation<N> isBetweenInclusive(
      @Nonnull N1 min, @Nonnull N2 max);

  /** Validate that the current target is greater than or equal to 0. */
  @Nonnull
  Validation<N> isPositiveOrZero();

  /** Validate that the current target is strictly greater than 0. */
  @Nonnull
  Validation<N> isPositive();
}
