/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember;

import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberIdIs;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.userIsMemberOfTheSpaceOfTheSpaceMember;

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
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.SpaceMemberService;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class SpaceMemberAuthorizationService extends BaseAuthorizationService {

  private final SpaceMemberService spaceMemberService;

  @Inject
  SpaceMemberAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull SpaceMemberService spaceMemberService) {
    super(subject);
    this.spaceMemberService = spaceMemberService;
  }

  @Nonnull
  UserId authorizeCreate() {
    ensureAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetSpaceMemberQuery authorizeGet(@Nonnull GetSpaceMemberQuery query) {
    // define policy
    final Specification<SpaceMember> filters = addAuthorizationFilters(
        SpecificationBuilder.newBuilder(spaceMemberIdIs(query.spaceMemberId())));

    // fetch the space member to enforce the policy
    final Optional<SpaceMemberSummaryDto> spaceMember =
        spaceMemberService
            .listSpaceMembers(Query.with(filters))
            .getData().stream().findFirst();

    // if query was successful then the client may fetch the full representation
    if (spaceMember.isPresent()) {
      final SpaceMemberSummaryDto foundSpaceMember = spaceMember.get();
      final String requestedSpaceMemberId = query.spaceMemberId().asString();
      if (requestedSpaceMemberId.equals(foundSpaceMember.getId())) {
        return query;
      } else {
        throw new SpaceMemberNotFoundException(query.spaceMemberId());
      }
    } else {
      throw new SpaceMemberNotFoundException(query.spaceMemberId());
    }
  }

  @Nonnull
  Query<SpaceMember> authorizeList(@Nonnull Query<SpaceMember> query) {
    final Specification<SpaceMember> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.<SpaceMember>newBuilder(query).filter(authorizationFilters).build();
  }


  // read policy
  private @Nonnull Specification<SpaceMember> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<SpaceMember> filters) {
    ensureAuthenticated();

    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheSpaceMember(subject.getIdNonNull()));
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filters.build();
  }
}
