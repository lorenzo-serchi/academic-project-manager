/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space;

import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIdIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsDiscoverable;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsNotDiscoverable;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.userIsMemberOfTheSpace;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class SpaceAuthorizationService {

  private final SpaceService spaceService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  SpaceAuthorizationService(
      @Nonnull SpaceService spaceService,
      @Nonnull LoggedUser subject,
      @Nonnull AuthzUtils authzUtils) {
    this.spaceService = spaceService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserId authorizeCreate() {
    authzUtils.ensureAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetSpaceQuery authorizeGet(@Nonnull GetSpaceQuery query) {
    final Specification<Space> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(spaceIdIs(query.spaceId())));
    if (!spaceService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  Query<Space, SpaceCursor> authorizeList(@Nonnull Query<Space, SpaceCursor> query) {
    final Specification<Space> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query).filter(authorizationFilters).build();
  }

  void authorizeUpdate(@Nonnull SpaceDto space) {
    authzUtils.ensureAuthenticated();
    if (!subject.hasId(space.getOrganizer().getId())) {
      throw new ForbiddenException();
    }
  }

  // policy for reading
  private @Nonnull Specification<Space> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Space> filters) {
    // the space must be discoverable if the user is not an admin, student, or professor
    if (!subject.isAdmin() && !subject.isStudent() && !subject.isProfessor()) {
      filters.and(spaceIsDiscoverable());
    }

    // must be a space member if the space is hidden
    if (subject.isStudent() || subject.isProfessor()) {
      filters.and(userIsMemberOfTheSpace(subject.getIdNonNull()).when(spaceIsNotDiscoverable()));
    }

    return filters.build();
  }
}
