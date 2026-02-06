/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.auth;

import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIdIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceOrganizerHasUserId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class AuthzUtils {

  private final LoggedUser subject;
  private final SpaceService spaceService;

  protected AuthzUtils(@Nonnull LoggedUser subject, @Nonnull SpaceService spaceService) {
    this.subject = subject;
    this.spaceService = spaceService;
  }

  public void ensureAuthenticated() {
    _ensureAuthenticated();
  }

  public void ensureOrganizerOfSpace(@Nonnull SpaceId spaceId) {
    _ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    final Specification<Space> spec =
        SpecificationBuilder.<Space>newBuilder()
            .and(spaceIdIs(spaceId))
            // creator must be the organizer of the space
            .and(spaceOrganizerHasUserId(subjectId))
            .build();
    if (!spaceService.existsToSatisfy(spec)) {
      throw new ForbiddenException();
    }
  }

  private void _ensureAuthenticated() {
    if (subject.isAnonymous()) {
      throw new NotAuthorizedException("Bearer"); // FIXME: hardcoded
    }
  }
}
