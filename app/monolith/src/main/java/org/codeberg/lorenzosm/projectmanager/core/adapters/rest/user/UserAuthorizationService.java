/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.user;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.not;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.whenever;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.userIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.userRoleIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.UserIdentity;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.UserCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.UserService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserRole;

@ApplicationScoped
public class UserAuthorizationService {

  private final UserService userService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  UserAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull UserService userService,
      @Nonnull AuthzUtils authzUtils) {
    this.userService = userService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeUserUpdate(@Nonnull UserUpdateCommand updateCommand) {
    return authorizeUserWrite(updateCommand.userId());
  }

  void authorizeUserTombstoning(@Nonnull UserIdExt userId) {
    authorizeUserWrite(userId);
  }

  @Nonnull
  UserListQuery authorizeUserListQuery(@Nonnull UserListQuery query) {
    return UserListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  @Nonnull
  UserFetchQuery authorizeUserFetchQuery(@Nonnull UserFetchQuery query) {
    // FIXME [security] filter out optional fields based on user identity (e.g.,
    //   EMAIL/EMAIL_VERIFIED/CONTACT_EMAL/etc...
    if (!userService.existsToSatisfy(userIdIs(query.userId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  UserCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull UserDto user) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(() -> authorizeUserWrite(UserIdExt.of(user.id())));
    return new UserCapabilities<>(
        writeCapability, writeCapability, writeCapability, writeCapability, writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt authorizeUserWrite(@Nonnull UserIdExt userId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isAdmin() && !subject.hasId(userId)) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  // read policy
  private @Nonnull Specification<User> getAuthorizationFilters() {
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor() || subject.isStudent()) {
      return whenever(not(userIdIs(subject.getIdNonNull())).then(userRoleIs(UserRole.PROFESSOR)));
    } else {
      return userRoleIs(UserRole.PROFESSOR);
    }
  }
}
