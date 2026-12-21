/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Arrays;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertionRunner;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertionRunnerType;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.TriDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

/** Represents whether a user is able to perform an action within the Domain. */
public class DomainCapability extends Capability<DomainException> {

  public DomainCapability(boolean granted, @Nullable Set<DomainException> domainExceptions) {
    super(granted, domainExceptions);
  }

  public static @Nonnull DomainCapability ofGranted() {
    return new DomainCapability(true, null);
  }

  public static @Nonnull DomainCapability ofUnavailable() {
    return new DomainCapability(false, null);
  }

  public static @Nonnull DomainCapability ofUnavailable(
      @Nonnull DomainException... domainExceptions) {
    return ofUnavailable(Arrays.stream(domainExceptions).collect(Collectors.toSet()));
  }

  public static @Nonnull DomainCapability ofUnavailable(
      @Nonnull Set<DomainException> domainExceptions) {
    return new DomainCapability(false, domainExceptions);
  }

  public static @Nonnull DomainCapability fromDomainException(
      @Nonnull Supplier<DomainException> domainExceptionSupplier) {
    return ofUnavailable(domainExceptionSupplier.get());
  }

  public static @Nonnull DomainCapability fromDomainException(
      @Nonnull DomainException domainException) {
    return ofUnavailable(domainException);
  }

  // FIXME [maintainability] [dry] similar code with other #fromDomainAssertion
  public static <T> @Nonnull DomainCapability fromDomainAssertion(
      @Nonnull DomainAssertion<T> domainAssertion, @Nonnull T target) {
    final DomainAssertionRunner assertionBuilder =
        DomainAssertionRunner.withOptions(
            AssertionRunnerOptions.newBuilder()
                .ofType(DomainAssertionRunnerType.COLLECTOR)
                .build());
    domainAssertion.runWith(target, assertionBuilder);
    final Set<DomainException> domainExceptions = assertionBuilder.getDomainExceptions();
    return domainExceptions.isEmpty() ? ofGranted() : ofUnavailable(domainExceptions);
  }

  // FIXME [maintainability] [dry] similar code with other #fromDomainAssertion
  public static <T, U> @Nonnull DomainCapability fromDomainAssertion(
      @Nonnull BiDomainAssertion<T, U> domainAssertion, @Nonnull T target1, @Nonnull U target2) {
    final DomainAssertionRunner assertionBuilder =
        DomainAssertionRunner.withOptions(
            AssertionRunnerOptions.newBuilder()
                .ofType(DomainAssertionRunnerType.COLLECTOR)
                .build());
    domainAssertion.runWith(target1, target2, assertionBuilder);
    final Set<DomainException> domainExceptions = assertionBuilder.getDomainExceptions();
    return domainExceptions.isEmpty() ? ofGranted() : ofUnavailable(domainExceptions);
  }

  // FIXME [maintainability] [dry] similar code with other #fromDomainAssertion
  public static <T, U, V> @Nonnull DomainCapability fromDomainAssertion(
      @Nonnull TriDomainAssertion<T, U, V> domainAssertion,
      @Nonnull T target1,
      @Nonnull U target2,
      @Nonnull V target3) {
    final DomainAssertionRunner assertionBuilder =
        DomainAssertionRunner.withOptions(
            AssertionRunnerOptions.newBuilder()
                .ofType(DomainAssertionRunnerType.COLLECTOR)
                .build());
    domainAssertion.runWith(target1, target2, target3, assertionBuilder);
    final Set<DomainException> domainExceptions = assertionBuilder.getDomainExceptions();
    return domainExceptions.isEmpty() ? ofGranted() : ofUnavailable(domainExceptions);
  }

  /**
   * Returns a new {@code DomainCapability} with granted status as the logical AND between the two
   * values, and selects this capability's reason if not {@code null}, else {@code that}'s reason is
   * used
   */
  public @Nonnull DomainCapability and(@Nonnull DomainCapability that) {
    return new DomainCapability(
        this.isGranted() && that.isGranted(),
        this.getDenialReasons() != null ? this.getDenialReasons() : that.getDenialReasons());
  }

  /**
   * If this capability is not granted, then (if present) one of the Domain Exception causing it
   * will be thrown.
   */
  public void assertGranted() {
    final Set<DomainException> denialReasons = getDenialReasonsInternal();
    if (denialReasons != null && !denialReasons.isEmpty()) {
      throw denialReasons.stream().findAny().get();
    }
  }
}
