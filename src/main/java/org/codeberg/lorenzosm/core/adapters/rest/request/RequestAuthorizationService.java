/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request;

import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.organizerOfSpaceOfTheRequestHasId;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requestIdIs;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requesterOfRequestHasUserId;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.reviewerOfRequestHasUserId;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.typeOfRequestIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.request.in.GetRequestQuery;
import org.codeberg.lorenzosm.core.application.services.request.RequestService;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class RequestAuthorizationService extends BaseAuthorizationService {

  private final RequestService requestService;

  @Inject
  RequestAuthorizationService(@Nonnull LoggedUser subject, @Nonnull RequestService requestService) {
    super(subject);
    this.requestService = requestService;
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
  GetRequestQuery authorizeGet(@Nonnull GetRequestQuery query) {
    final Specification<Request> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(requestIdIs(query.requestId())));
    if (!requestService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  Query<Request> authorizeList(@Nonnull Query<Request> query) {
    final Specification<Request> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.<Request>newBuilder(query).filter(authorizationFilters).build();
  }

  @Nonnull
  UserId authorizeRequestReview() {
    ensureAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  // policy for reading
  private @Nonnull Specification<Request> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Request> filters) {
    ensureAuthenticated();

    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isAdmin()) {
      if (subject.isProfessor()) {
        filters
            .and(organizerOfSpaceOfTheRequestHasId(subjectId))
            .and(typeOfRequestIs(RequestType.TEAM_JOIN).negate());
      } else {
        filters.and(
            // FIXME: team leader should be able to view the TEAM_JOIN request directed at their
            // team.
            requesterOfRequestHasUserId(subjectId).or(reviewerOfRequestHasUserId(subjectId)));
      }
    }

    return filters.build();
  }
}
