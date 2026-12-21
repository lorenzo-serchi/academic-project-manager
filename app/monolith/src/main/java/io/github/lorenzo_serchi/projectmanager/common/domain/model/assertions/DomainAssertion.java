/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions;

import jakarta.annotation.Nonnull;
import java.util.function.Supplier;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.Builder;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

@FunctionalInterface
public interface DomainAssertion<T> {

  /**
   * Uses the provided {@code assertionRunner} to run this assertion on the provided {@code target}.
   *
   * @see DomainAssertionRunner#addException(Supplier)
   */
  void runWith(@Nonnull T target, @Nonnull DomainAssertionRunner assertionRunner);

  /**
   * Returns {@code true} iff {@link #runWith(Object, DomainAssertionRunner)} resulted in no
   * exceptions.
   */
  default boolean isGrantedFor(@Nonnull T target) {
    final DomainAssertionRunner thrower = DomainAssertionRunner.ofThrower();
    runWith(target, thrower);
    return thrower.isGranted();
  }

  /**
   * Returns {@code true} iff {@link #runWith(Object, DomainAssertionRunner)} resulted in no
   * (not-ignored) exceptions.
   */
  default boolean isGrantedFor(@Nonnull T target, @Nonnull Builder optionsBuilder) {
    final DomainAssertionRunner runner =
        DomainAssertionRunner.withOptions(
            optionsBuilder.ofType(DomainAssertionRunnerType.THROWER).build());
    try {
      runWith(target, runner);
    } catch (DomainException ignored) {
      return false;
    }
    return runner.isGranted();
  }

  default void assertFor(@Nonnull T target) {
    runWith(target, DomainAssertionRunner.ofThrower());
  }
}
