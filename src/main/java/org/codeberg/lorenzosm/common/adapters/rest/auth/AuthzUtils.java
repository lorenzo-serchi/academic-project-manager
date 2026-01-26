/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.auth;


import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.NotAuthorizedException;

@Dependent
public class AuthzUtils {

  private final LoggedUser subject;
  private final SpaceService spaceService;

  protected AuthzUtils(@Nonnull LoggedUser subject) {
    this.subject = subject;
  }

  public void ensureAuthenticated() {
    if (subject.isAnonymous()) {
      throw new NotAuthorizedException("Bearer"); // FIXME: hardcoded
    }
  }
}
