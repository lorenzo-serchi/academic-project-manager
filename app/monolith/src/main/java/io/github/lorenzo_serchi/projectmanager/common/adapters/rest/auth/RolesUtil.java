/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth;

import static java.util.Collections.emptySet;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.user.KeycloakMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME [portability] this uses io.quarkus.security.identity.SecurityIdentity, (which is Quarkus
//  specific) to determine whether a user has a given role or not.
@RequestScoped
class RolesUtil {

  private static final String STUDENT = AuthRolesConfig.STUDENT;
  private static final String PROFESSOR = AuthRolesConfig.PROFESSOR;
  private static final String ADMIN = AuthRolesConfig.ADMIN;
  private static final Set<Set<String>> ALLOWED_ROLE_COMBINATIONS =
      Set.of(
          emptySet(),
          Set.of(STUDENT),
          Set.of(PROFESSOR),
          Set.of(ADMIN),
          Set.of(STUDENT, ADMIN),
          Set.of(PROFESSOR, ADMIN));
  private static final Logger log = LoggerFactory.getLogger(RolesUtil.class);

  private final Set<String> kcRoles;
  private final Set<UserRole> appRoles;

  @Inject
  RolesUtil(@Nonnull SecurityIdentity securityIdentity, @Nonnull KeycloakMapper kcMapper) {
    this.kcRoles = getSubjectRoles(securityIdentity::hasRole);
    this.appRoles = kcMapper.toDomain(this.kcRoles);
    if (!ALLOWED_ROLE_COMBINATIONS.contains(this.kcRoles)) {
      log.error("Unsupported role combination '{}'", kcRoles);
      throw new ForbiddenException();
    }
  }

  private static @Nonnull Set<String> getSubjectRoles(@Nonnull Predicate<String> roleChecker) {
    final Set<String> roles = new HashSet<>();
    for (String role : AuthRolesConfig.AUTH_ROLES) {
      if (roleChecker.test(role)) {
        roles.add(role);
      }
    }
    return Set.copyOf(roles);
  }

  public @Nonnull Set<UserRole> getRoles() {
    return appRoles;
  }

  boolean isStudent() {
    return kcRoles.contains(STUDENT);
  }

  boolean isProfessor() {
    return kcRoles.contains(PROFESSOR);
  }

  boolean isAdmin() {
    return kcRoles.contains(ADMIN);
  }
}
