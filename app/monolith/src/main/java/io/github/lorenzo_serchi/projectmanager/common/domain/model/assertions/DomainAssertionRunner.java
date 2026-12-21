/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public final class DomainAssertionRunner {

  private final AssertionRunnerOptions options;
  private final Set<DomainException> domainExceptions;
  private final Set<DomainException> notThrownDomainExceptions;
  private final Set<DomainException> ignoredDomainExceptions;

  public DomainAssertionRunner(@Nonnull AssertionRunnerOptions options) {
    this.options = options;
    this.domainExceptions = new HashSet<>();
    this.notThrownDomainExceptions = new HashSet<>();
    this.ignoredDomainExceptions = new HashSet<>();
  }

  public static @Nonnull DomainAssertionRunner ofThrower() {
    return new DomainAssertionRunner(
        AssertionRunnerOptions.newBuilder().ofType(DomainAssertionRunnerType.THROWER).build());
  }

  public static @Nonnull DomainAssertionRunner withOptions(
      @Nonnull AssertionRunnerOptions options) {
    return new DomainAssertionRunner(options);
  }

  /**
   * Either stores or throws the provided {@code DomainException} depending on this builder's
   * configured options:
   *
   * <ul>
   *   <li>If configured as a {@link DomainAssertionRunnerType#THROWER THROWER}, the exception is
   *       thrown (unless instructed otherwise).
   *   <li>If configured as a {@link DomainAssertionRunnerType#COLLECTOR COLLECTOR}, the exception
   *       is not thrown and stored for later retrieval (unless instructed otherwise).
   * </ul>
   *
   * @see AssertionRunnerOptions
   */
  public @Nonnull DomainAssertionRunner addException(
      @Nonnull Supplier<DomainException> domainExceptionSupplier) {
    return doAddException(domainExceptionSupplier.get());
  }

  /**
   * Either stores or throws the provided {@code DomainException} depending on this builder's
   * configured options:
   *
   * <ul>
   *   <li>If configured as a {@link DomainAssertionRunnerType#THROWER THROWER}, the exception is
   *       thrown (unless instructed otherwise).
   *   <li>If configured as a {@link DomainAssertionRunnerType#COLLECTOR COLLECTOR}, the exception
   *       is not thrown and stored for later retrieval (unless instructed otherwise).
   * </ul>
   *
   * @see AssertionRunnerOptions
   */
  public @Nonnull DomainAssertionRunner addException(@Nonnull DomainException domainException) {
    return doAddException(domainException);
  }

  private @Nonnull DomainAssertionRunner doAddException(@Nonnull DomainException domainException) {
    Objects.requireNonNull(domainException);
    if (options.shouldIgnore(domainException)) {
      ignoredDomainExceptions.add(domainException);
    } else {
      switch (options.assertionBuilderType()) {
        case THROWER -> {
          if (options.shouldThrow(domainException)) {
            throw domainException;
          } else {
            notThrownDomainExceptions.add(domainException);
          }
        }
        case COLLECTOR -> domainExceptions.add(domainException);
        default ->
            throw new IllegalStateException("Unexpected value: " + options.assertionBuilderType());
      }
    }
    return this;
  }

  /** Returns {@code true} iff no (not-ignored) exceptions occurred. */
  public boolean isGranted() {
    return domainExceptions.isEmpty() && notThrownDomainExceptions.isEmpty();
  }

  public @Nonnull Set<DomainException> getDomainExceptions() {
    return Set.copyOf(domainExceptions);
  }
}
