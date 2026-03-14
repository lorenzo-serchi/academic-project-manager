/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember;

import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberIdIs;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.userIsMemberOfTheSpaceOfTheSpaceMember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.services.spacemember.SpaceMemberService;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class SpaceMemberAuthorizationService {

  private final SpaceMemberService spaceMemberService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  SpaceMemberAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull SpaceMemberService spaceMemberService,
      @Nonnull AuthzUtils authzUtils) {
    this.spaceMemberService = spaceMemberService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserId authorizeCreate() {
    authzUtils.ensureAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetSpaceMemberQuery authorizeGet(@Nonnull GetSpaceMemberQuery query) {
    final Specification<SpaceMember> filters =
        addAuthorizationFilters(
            SpecificationBuilder.newBuilder(spaceMemberIdIs(query.spaceMemberId())));
    if (!spaceMemberService.existsToSatisfy(filters)) {
      throw new SpaceMemberNotFoundException(query.spaceMemberId());
    }
    return query;
  }

  @Nonnull
  Query<SpaceMember, SpaceMemberCursor> authorizeList(
      @Nonnull Query<SpaceMember, SpaceMemberCursor> query) {
    final Specification<SpaceMember> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query)
        .filter(authorizationFilters)
        .build();
  }

  // read policy
  private @Nonnull Specification<SpaceMember> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<SpaceMember> filters) {
    authzUtils.ensureAuthenticated();
    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheSpaceMember(subject.getIdNonNull()));
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return filters.build();
  }
}
