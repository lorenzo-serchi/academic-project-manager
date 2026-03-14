/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface UserSpecification extends LeafSpecification<User> {

  static @Nonnull ByUserIdIn userIdIsIn(@Nonnull Set<UserId> ids) {
    return new ByUserIdIn(ids);
  }

  static @Nonnull ByUserIdIn userHasId(@Nonnull UserId id) {
    return new ByUserIdIn(Set.of(id));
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

  static ByCreatedBefore userIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByCreatedAfterOrAt userIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByRole userRoleIs(@Nonnull Role role) {
    return new ByRole(role);
  }

  record ByUserIdIn(@Nonnull Set<UserId> ids) implements UserSpecification {}

  record ByFullNameContains(@Nonnull String substring) implements UserSpecification {}

  record ByFirstName(@Nonnull String firstName) implements UserSpecification {}

  record ByLastName(@Nonnull String lastName) implements UserSpecification {}

  record ByEmailVerified(boolean value) implements UserSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements UserSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements UserSpecification {}

  record ByRole(@Nonnull Role role) implements UserSpecification {}
}
