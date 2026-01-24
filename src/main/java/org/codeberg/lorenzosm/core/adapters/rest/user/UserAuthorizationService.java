/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userHasId;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userRoleIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.application.services.user.UserService;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class UserAuthorizationService extends BaseAuthorizationService {

  private final UserService userService;

  @Inject
  UserAuthorizationService(@Nonnull LoggedUser subject, @Nonnull UserService userService) {
    super(subject);
    this.userService = userService;
  }

  @Nonnull
  Query<User> authorizeList(@Nonnull Query<User> query) {
    final Specification<User> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.<User>newBuilder(query).filter(authorizationFilters).build();
  }

  @Nonnull
  GetUserQuery authorizeGet(@Nonnull GetUserQuery query) {
    final Specification<User> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(userHasId(query.userId())));
    if (!userService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  void authorizeUpdate(@Nonnull UpdateUserCommand updateCommand) {
    authorizeModify(updateCommand.userId());
  }

  void authorizeDelete(@Nonnull DeleteUserCommand command) {
    authorizeModify(command.userId());
  }

  // policy for reading
  private @Nonnull Specification<User> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<User> filters) {
    if (!subject.isAdmin()) {
      if (subject.isAnonymous()) {
        filters.and(userRoleIs(Role.PROFESSOR));
      } else {
        final UserId subjectId = subject.getIdNonNull();
        filters.and(whenever(userHasId(subjectId).negate()).then(userRoleIs(Role.PROFESSOR)));
      }
    }
    return filters.build();
  }

  // policy for writing
  private void authorizeModify(@Nonnull UserId userId) {
    ensureAuthenticated();
    if (!subject.isAdmin() && !subject.hasId(userId)) {
      throw new ForbiddenException();
    }
  }
}
