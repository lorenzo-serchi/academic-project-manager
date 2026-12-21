/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

/** Options to configure how a {@code DomainAssertionRunner} behaves. */
public class AssertionRunnerOptions {

  private final Set<DomainError> errorsToNotThrowOn;
  private final Set<DomainError> errorsToIgnore;
  private final DomainAssertionRunnerType assertionRunnerType;

  public AssertionRunnerOptions(@Nonnull Builder builder) {
    this.errorsToNotThrowOn = Set.copyOf(builder.errorsToNotThrowOn);
    this.errorsToIgnore = Set.copyOf(builder.errorsToIgnore);
    this.assertionRunnerType = builder.assertionRunnerType;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  /**
   * Returns a {@code AssertionOptions.Builder} instance usable to instruct a {@code
   * DomainAssertionRunner} not to throw an exception if any of the provided {@code domainErrors}
   * were to occur.
   *
   * <p>Note that this won't affect whether the resulting {@code DomainCapability} is granted or
   * not.
   */
  public static @Nonnull Builder notThrowingOn(@Nonnull DomainError... domainErrors) {
    return new Builder().notThrowingOn(domainErrors);
  }

  public boolean shouldThrow(@Nonnull DomainException domainException) {
    return !errorsToNotThrowOn.contains(domainException.domainError());
  }

  public boolean shouldIgnore(@Nonnull DomainException domainException) {
    return errorsToIgnore.contains(domainException.domainError());
  }

  public @Nonnull DomainAssertionRunnerType assertionBuilderType() {
    return assertionRunnerType;
  }

  public static final class Builder {

    private final Set<DomainError> errorsToNotThrowOn = new HashSet<>();
    private final Set<DomainError> errorsToIgnore = new HashSet<>();
    private DomainAssertionRunnerType assertionRunnerType;

    private Builder() {}

    public @Nonnull Builder notThrowingOn(@Nonnull DomainError... domainErrors) {
      errorsToNotThrowOn.addAll(Arrays.stream(domainErrors).collect(Collectors.toSet()));
      return this;
    }

    public @Nonnull Builder ignoring(@Nonnull DomainError... domainErrors) {
      errorsToIgnore.addAll(Arrays.stream(domainErrors).collect(Collectors.toSet()));
      return this;
    }

    public @Nonnull Builder ofType(@Nonnull DomainAssertionRunnerType assertionBuilderType) {
      this.assertionRunnerType = assertionBuilderType;
      return this;
    }

    public @Nonnull AssertionRunnerOptions build() {
      return new AssertionRunnerOptions(this);
    }
  }
}
