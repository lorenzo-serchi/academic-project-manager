/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.auth;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.NotAuthorizedException;

public abstract class BaseAuthorizationService {

  protected final LoggedUser subject;

  protected BaseAuthorizationService(@Nonnull LoggedUser subject) {this.subject = subject;}

  protected final void ensureAuthenticated() {
    if (subject.isAnonymous()) {
      throw new NotAuthorizedException("Bearer"); // FIXME: hardcoded
    }
  }
}
