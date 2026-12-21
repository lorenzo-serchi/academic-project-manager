/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth;

import java.util.Set;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

/**
 * Application-wide constants keeping track of how RBAC realm roles used by the application are
 * represented in JWTs from the IdP.
 */
public class AuthRolesConfig {

  public static final String STUDENT;
  public static final String PROFESSOR;
  public static final String ADMIN;
  public static final Set<String> AUTH_ROLES;

  static {
    Config config = ConfigProvider.getConfig();
    STUDENT = config.getValue("app.allowed-roles.student", String.class);
    PROFESSOR = config.getValue("app.allowed-roles.professor", String.class);
    ADMIN = config.getValue("app.allowed-roles.admin", String.class);
    AUTH_ROLES = Set.of(STUDENT, PROFESSOR, ADMIN);
  }

  private AuthRolesConfig() {
    // This utility class should not be instantiated
  }
}
