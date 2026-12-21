/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;

public sealed interface UserSpecification extends LeafSpecification<User> {

  static @Nonnull ByIdIn userIdIsIn(@Nonnull Set<UserIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByIdIn userIdIs(@Nonnull UserIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByDbIdIn userDbIdIsIn(@Nonnull Set<Long> userDbIds) {
    return new ByDbIdIn(Set.copyOf(userDbIds));
  }

  static @Nonnull ByFullNameContains userFullNameContains(@Nonnull String substring) {
    return new ByFullNameContains(substring);
  }

  static @Nonnull ByFirstName userFirstNameIs(@Nonnull String firstName) {
    return new ByFirstName(firstName);
  }

  static @Nonnull ByLastName userLastNameIs(@Nonnull String lastName) {
    return new ByLastName(lastName);
  }

  static @Nonnull ByEmailVerified userEmailVerificationStatusIs(boolean value) {
    return new ByEmailVerified(value);
  }

  static @Nonnull ByEmailVerified userEmailIsVerified() {
    return new ByEmailVerified(true);
  }

  static @Nonnull ByEmailVerified userEmailIsNotVerified() {
    return new ByEmailVerified(false);
  }

  static @Nonnull ByCreatedBefore userIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByCreatedAfterOrAt userIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByRole userRoleIs(@Nonnull UserRole userRole) {
    return new ByRole(userRole);
  }

  record ByIdIn(@Nonnull Set<UserIdExt> ids) implements UserSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> userDbIds) implements UserSpecification {}

  record ByFullNameContains(@Nonnull String substring) implements UserSpecification {}

  record ByFirstName(@Nonnull String firstName) implements UserSpecification {}

  record ByLastName(@Nonnull String lastName) implements UserSpecification {}

  record ByEmailVerified(boolean value) implements UserSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements UserSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements UserSpecification {}

  record ByRole(@Nonnull UserRole userRole) implements UserSpecification {}
}
