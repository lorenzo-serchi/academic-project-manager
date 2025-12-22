/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class SpaceAuthorizationService extends BaseAuthorizationService {

  private final SpaceService spaceService;

  @Inject
  SpaceAuthorizationService(
      @Nonnull SpaceService spaceService,
      @Nonnull LoggedUser subject) {
    super(subject);
    this.spaceService = spaceService;
  }

  @Nonnull
  UserId authorizeCreate() {
    ensureAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetSpaceQuery authorizeGet(@Nonnull GetSpaceQuery query) {
    // define policy
    final Specification<Space> filters = addAuthorizationFilters(
        SpecificationBuilder.newBuilder(spaceIdIs(query.spaceId())));

    // fetch the space to enforce the policy
    final Optional<SpaceDto> space =
        spaceService
            .listSpaces(Query.with(filters))
            .getData().stream().findFirst();

    // if query was successful then the client may fetch the full representation
    if (space.isPresent()) {
      final SpaceDto foundSpace = space.get();
      final String requestedSpaceId = query.spaceId().asString();
      if (requestedSpaceId.equals(foundSpace.getId())) {
        return query;
      } else {
        throw new SpaceNotFoundException(query.spaceId());
      }
    } else {
      throw new SpaceNotFoundException(query.spaceId());
    }
  }

  @Nonnull
  Query<Space> authorizeList(@Nonnull Query<Space> query) {
    final Specification<Space> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.<Space>newBuilder(query).filter(authorizationFilters).build();
  }

  void authorizeUpdate(@Nonnull SpaceDto space) {
    ensureAuthenticated();

    final UserId organizerId = UserId.of(space.getOrganizer().getId());
    if (!subject.hasId(organizerId)) {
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
      filters.and(
          userIsMemberOfTheSpace(subject.getIdNonNull()).when(spaceIsNotDiscoverable())
      );
    }

    return filters.build();
  }
}
