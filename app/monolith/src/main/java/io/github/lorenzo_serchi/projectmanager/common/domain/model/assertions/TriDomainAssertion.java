/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions;

import jakarta.annotation.Nonnull;
import java.util.function.Supplier;

@FunctionalInterface
public interface TriDomainAssertion<T, U, V> {

  /**
   * Uses the provided {@code assertionRunner} to run this assertion on the provided targets.
   *
   * @see DomainAssertionRunner#addException(Supplier)
   */
  void runWith(
      @Nonnull T target1,
      @Nonnull U target2,
      @Nonnull V target3,
      @Nonnull DomainAssertionRunner assertionRunner);

  default void assertFor(@Nonnull T target1, @Nonnull U target2, @Nonnull V target3) {
    runWith(target1, target2, target3, DomainAssertionRunner.ofThrower());
  }
}
