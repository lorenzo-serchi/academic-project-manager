/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.number;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

abstract class AbstractComparableValidate<C extends Comparable<? super C>> {
  protected final C target;
  protected final String targetName;

  protected AbstractComparableValidate(@Nonnull C target, @Nullable String targetName) {
    this.target = target;
    this.targetName = targetName;
  }

  public final @Nonnull Validation<C> isGreaterThanOrEqualTo(@Nonnull C value) {
    if (target.compareTo(value) >= 0) {
      return Validation.ofSuccess(target);
    } else {
      return Validation.ofFailure(
          target,
          () ->
              new IllegalArgumentException(
                  targetName != null
                      ? String.format(
                          "The value %s for the parameter %s is not greater than or equal to %s",
                          this.target, this.targetName, value)
                      : String.format(
                          "The value %s is not greater than or equal to %s", this.target, value)));
    }
  }

  public final @Nonnull Validation<C> isGreaterThan(@Nonnull C value) {
    if (target.compareTo(value) > 0) {
      return Validation.ofSuccess(target);
    } else {
      return Validation.ofFailure(
          target,
          () ->
              new IllegalArgumentException(
                  targetName != null
                      ? String.format(
                          "The value %s for the parameter %s is not strictly greater than %s",
                          this.target, this.targetName, value)
                      : String.format(
                          "The value %s is not strictly greater than %s", this.target, value)));
    }
  }

  public final @Nonnull Validation<C> isLessThan(@Nonnull C value) {
    if (target.compareTo(value) < 0) {
      return Validation.ofSuccess(target);
    } else {
      return Validation.ofFailure(
          target,
          () ->
              new IllegalArgumentException(
                  targetName != null
                      ? String.format(
                          "The value %s for the parameter %s is not less than %s",
                          this.target, this.targetName, value)
                      : String.format("The value %s is not less than %s", this.target, value)));
    }
  }

  public final @Nonnull Validation<C> isBetweenInclusive(@Nonnull C min, @Nonnull C max) {
    if (target.compareTo(min) >= 0 && target.compareTo(max) <= 0) {
      return Validation.ofSuccess(target);
    } else {
      return Validation.ofFailure(
          target,
          () ->
              new IllegalArgumentException(
                  targetName != null
                      ? String.format(
                          "The value %s for the parameter %s is not in the specified inclusive range of %s to %s",
                          this.target, this.targetName, min, max)
                      : String.format(
                          "The value %s is not in the specified inclusive range of %s to %s",
                          this.target, min, max)));
    }
  }
}
