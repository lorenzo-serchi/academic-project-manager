/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.auth;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.jwt.JsonWebToken;

// FIXME: [portability] this uses io.quarkus.security.identity.SecurityIdentity, (which is Quarkus
//  specific) to determine whether a user has a given role or not.
@RequestScoped
public class LoggedUser {

  private final UserId userId;
  private final RolesUtil rolesUtil;

  @Inject
  public LoggedUser(
      @Nonnull JsonWebToken jwt,
      @Nonnull SecurityIdentity securityIdentity) {
    final String subject = jwt.getSubject();
    this.userId = subject != null ? UserId.of(subject) : null;
    this.rolesUtil = RolesUtil.fromRoleChecker(securityIdentity::hasRole);
  }

  /**
   * Checks whether the user has the given {@code id}.
   *
   * @return true iff the user is authenticated and has the given {@code id}.
   */
  public boolean hasId(@Nullable UserId id) {
    return isAuthenticated() && userId.equals(id);
  }

  /**
   * Checks whether the user has the given {@code id}.
   *
   * @return true iff the user is authenticated and has the given {@code id}.
   */
  public boolean hasId(@Nullable String id) {
    return isAuthenticated() && userId.asString().equals(id);
  }

  /**
   * Returns the identifier of the currently authenticated user.
   *
   * @see #getIdNonNull()
   */
  public @Nullable UserId getId() {
    return userId;
  }

  /**
   * Returns the identifier of the currently authenticated user.
   *
   * @return the {@code UserId} of the authenticated user.
   * @throws NullPointerException if the user is not authenticated.
   * @see #isAnonymous()
   */
  public @Nonnull UserId getIdNonNull() {
    return Objects.requireNonNull(userId);
  }

  public boolean isAnonymous() {
    return !isAuthenticated();
  }

  private boolean isAuthenticated() {
    return userId != null;
  }

  public boolean isStudent() {
    return rolesUtil.isStudent();
  }

  public boolean isProfessor() {
    return rolesUtil.isProfessor();
  }

  public boolean isAdmin() {
    return rolesUtil.isAdmin();
  }
}
