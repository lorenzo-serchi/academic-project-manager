/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions;

import jakarta.annotation.Nonnull;
import java.util.Set;
import java.util.function.Supplier;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.Builder;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

@FunctionalInterface
public interface BiDomainAssertion<T, U> {

  /**
   * Uses the provided {@code assertionRunner} to run this assertion on the provided targets.
   *
   * @see DomainAssertionRunner#addException(Supplier)
   */
  void runWith(
      @Nonnull T target1, @Nonnull U target2, @Nonnull DomainAssertionRunner assertionRunner);

  /**
   * Uses the provided {@code assertionRunner} to run this assertion on the provided targets.
   *
   * @see DomainAssertionRunner#addException(Supplier)
   */
  default void runWith(
      @Nonnull T target1,
      @Nonnull Set<U> targets2,
      @Nonnull DomainAssertionRunner assertionRunner) {
    targets2.forEach(target2 -> runWith(target1, target2, assertionRunner));
  }

  default void assertFor(@Nonnull T target1, @Nonnull U target2) {
    runWith(target1, target2, DomainAssertionRunner.ofThrower());
  }

  default void assertFor(@Nonnull T target1, @Nonnull U target2, @Nonnull Builder optionsBuilder) {
    runWith(
        target1,
        target2,
        DomainAssertionRunner.withOptions(
            optionsBuilder.ofType(DomainAssertionRunnerType.THROWER).build()));
  }

  /**
   * Returns {@code true} iff {@link #runWith(Object, Object, DomainAssertionRunner)} resulted in no
   * (not-ignored) exceptions.
   */
  default boolean isGrantedFor(
      @Nonnull T target1, @Nonnull U target2, @Nonnull Builder optionsBuilder) {
    final DomainAssertionRunner runner =
        DomainAssertionRunner.withOptions(
            optionsBuilder.ofType(DomainAssertionRunnerType.THROWER).build());
    try {
      runWith(target1, target2, runner);
    } catch (DomainException ignored) {
      return false;
    }
    return runner.isGranted();
  }
}
