/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class InboxAuthorizationService {

  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  InboxAuthorizationService(@Nonnull LoggedUser subject, @Nonnull AuthzUtils authzUtils) {
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserId authorizeGetInbox() {
    authzUtils.ensureAuthenticated();
    return subject.getIdNonNull();
  }

  @Nonnull
  UserId authorizeChangeUpdate() {
    authzUtils.ensureAuthenticated();
    return subject.getIdNonNull();
  }

  @Nonnull
  UserId authorizeGetUpdates() {
    authzUtils.ensureAuthenticated();
    return subject.getIdNonNull();
  }
}
