/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class UserAuthorizationService extends BaseAuthorizationService {

  @Inject
  UserAuthorizationService(@Nonnull LoggedUser subject) {
    super(subject);
  }

  @Nonnull
  Query<User> authorizeList(@Nonnull Query<User> query) {
    ensureAuthenticated();
    if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return query;
  }

  void authorizeGet(@Nonnull GetUserQuery query) {
    ensureAuthenticated();
    if (!subject.isAdmin() && !subject.hasId(query.userId())) {
      throw new ForbiddenException();
    }
  }

  void authorizeUpdate(@Nonnull UpdateUserCommand updateCommand) {
    authorizeModify(updateCommand.userId());
  }

  void authorizeDelete(@Nonnull DeleteUserCommand command) {
    authorizeModify(command.userId());
  }

  private void authorizeModify(@Nonnull UserId userId) {
    ensureAuthenticated();
    if (!subject.isAdmin() && !subject.hasId(userId)) {
      throw new ForbiddenException();
    }
  }
}
