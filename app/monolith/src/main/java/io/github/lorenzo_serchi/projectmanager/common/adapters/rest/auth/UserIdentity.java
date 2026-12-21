/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import org.eclipse.microprofile.jwt.JsonWebToken;

@RequestScoped
public class UserIdentity {

  private final UserIdExt userId;
  private final RolesUtil rolesUtil;

  @Inject
  UserIdentity(@Nonnull JsonWebToken jwt, @Nonnull RolesUtil rolesUtil) {
    this.userId = jwt.getSubject() != null ? UserIdExt.of(jwt.getSubject()) : null;
    this.rolesUtil = rolesUtil;
  }

  /**
   * Checks whether the user has the given {@code id}.
   *
   * @return true iff the user is authenticated and has the given {@code id}.
   */
  public boolean hasId(@Nullable UserIdExt id) {
    return isAuthenticated() && userId.equals(id);
  }

  /**
   * Checks whether the user has the given {@code id}.
   *
   * @return true iff the user is authenticated and has the given {@code id}.
   */
  public boolean hasId(@Nullable String id) {
    // FIXME [security] might be better to throw an exception if the user is not authenticated
    return isAuthenticated() && userId.toString().equals(id);
  }

  /**
   * Returns the identifier of the currently authenticated user, or {@code null} if the user is not
   * authenticated.
   *
   * @see #getIdNonNull()
   */
  public @Nullable UserIdExt getId() {
    return userId;
  }

  /**
   * Returns the identifier of the currently authenticated user.
   *
   * @return the {@code UserId} of the authenticated user.
   * @throws NullPointerException if the user is not authenticated.
   * @see #isAnonymous()
   */
  public @Nonnull UserIdExt getIdNonNull() {
    return Objects.requireNonNull(userId);
  }

  public @Nonnull Set<UserRole> getRoles() {
    return rolesUtil.getRoles();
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
