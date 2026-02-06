/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.auth;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

class RolesUtil {

  private static final Set<String> STUDENT = Set.of(AuthRolesConfig.STUDENT);
  private static final Set<String> PROFESSOR = Set.of(AuthRolesConfig.PROFESSOR);
  private static final Set<String> ADMIN = Set.of(AuthRolesConfig.ADMIN);
  private static final Set<String> STUDENT_ADMIN =
      Set.of(AuthRolesConfig.STUDENT, AuthRolesConfig.ADMIN);
  private static final Set<String> PROFESSOR_ADMIN =
      Set.of(AuthRolesConfig.PROFESSOR, AuthRolesConfig.ADMIN);

  private final Set<String> roles;

  private RolesUtil(@Nonnull Set<String> roles) {
    this.roles = Set.copyOf(roles);
  }

  static RolesUtil fromRoleChecker(@Nonnull Predicate<String> roleChecker) {
    final Set<String> roles = new HashSet<>();
    for (String role : AuthRolesConfig.AUTH_ROLES) {
      if (roleChecker.test(role)) {
        roles.add(role);
      }
    }
    return new RolesUtil(roles);
  }

  boolean isStudent() {
    return roles.containsAll(STUDENT);
  }

  boolean isProfessor() {
    return roles.containsAll(PROFESSOR);
  }

  boolean isAdmin() {
    return roles.containsAll(ADMIN);
  }
}
