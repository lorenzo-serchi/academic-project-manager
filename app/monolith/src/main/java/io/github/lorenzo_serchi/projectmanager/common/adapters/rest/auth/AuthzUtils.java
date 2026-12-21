/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsOrganizerOfTheSpace;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class AuthzUtils {

  private final UserIdentity subject;
  private final SpaceService spaceService;

  protected AuthzUtils(@Nonnull UserIdentity subject, @Nonnull SpaceService spaceService) {
    this.subject = subject;
    this.spaceService = spaceService;
  }

  public @Nonnull UserIdExt assertAuthenticated() {
    return doAssertAuthenticated();
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  public @Nonnull UserIdExt assertSubjectIsOrganizerOfSpace(@Nonnull SpaceIdExt spaceId) {
    final UserIdExt subjectId = doAssertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!spaceService.existsToSatisfy(
        spaceIdIs(spaceId).and(userIsOrganizerOfTheSpace(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAssertAuthenticated() {
    if (subject.isAnonymous()) {
      // FIXME [maintainability] [dry] hardcoded challenge. Derive from configuration instead.
      throw new NotAuthorizedException("Bearer");
    }
    return subject.getIdNonNull();
  }
}
