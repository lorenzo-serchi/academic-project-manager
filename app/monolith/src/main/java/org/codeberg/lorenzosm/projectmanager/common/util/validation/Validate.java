/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.util.validation;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.collection.SetValidate;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.collection.ValidationForCollections;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.number.ByteValidate;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.number.IntegerValidate;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.number.ValidationsForNumbers;

/** Utility that implements a Fluent interface for validation */
public final class Validate {
  private Validate() {}

  /**
   * Sets the target of the validation to an integer with the specified {@code value} and name
   * {@code valueName}
   */
  public static @Nonnull IntegerValidate that(int value, @Nonnull String valueName) {
    return ValidationsForNumbers.assertThat(value, valueName);
  }

  /** Sets the target of the validation to an integer with the specified {@code value} */
  public static @Nonnull IntegerValidate that(int value) {
    return ValidationsForNumbers.assertThat(value);
  }

  /** Sets the target of the validation to a byte with the specified {@code value} */
  public static @Nonnull ByteValidate that(byte value) {
    return ValidationsForNumbers.assertThat(value);
  }

  public static <E> @Nonnull SetValidate<E> that(@Nonnull Set<E> value, @Nonnull String valueName) {
    return ValidationForCollections.assertThat(value, valueName);
  }

  public static <E> @Nonnull SetValidate<E> that(@Nonnull Set<E> value) {
    return ValidationForCollections.assertThat(value);
  }
}
