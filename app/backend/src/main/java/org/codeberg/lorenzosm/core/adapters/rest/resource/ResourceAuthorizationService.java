/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.either;
import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceIdIs;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceIsPublished;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.userIsAdvisorOfTheAssignmentOfTheResource;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.userIsCandidateOfTheAssignmentOfTheResource;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.userIsMemberOfTheSpaceOfTheResource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.resource.in.DownloadFileQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.GetResourceQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.services.resource.ResourceService;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class ResourceAuthorizationService {

  private final ResourceService resourceService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  ResourceAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull ResourceService resourceService,
      @Nonnull AuthzUtils authzUtils) {
    this.resourceService = resourceService;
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
  DownloadFileQuery authorizeDownload(@Nonnull DownloadFileQuery query) {
    final Specification<Resource> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(resourceIdIs(query.resourceId())));
    if (!resourceService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  GetResourceQuery authorizeGet(@Nonnull GetResourceQuery query) {
    final Specification<Resource> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(resourceIdIs(query.resourceId())));
    if (!resourceService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }

    // add authz filters to the query for children resources
    final Specification<Resource> childrenResourcesFilters =
        addAuthorizationFilters(
            SpecificationBuilder.newBuilder(query.childrenResourcesQuery().filters()));
    final var authorizedChildrenResourcesQuery =
        Query.newBuilder(query.childrenResourcesQuery())
            .filter(childrenResourcesFilters)
            .build();

    return new GetResourceQuery(query.resourceId(), authorizedChildrenResourcesQuery);
  }

  @Nonnull
  Query<Resource, ResourceCursor> authorizeList(@Nonnull Query<Resource, ResourceCursor> query) {
    final Specification<Resource> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query).filter(authorizationFilters).build();
  }

  // policy for reading
  private @Nonnull Specification<Resource> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Resource> filters) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (subject.isStudent() || subject.isProfessor()) {
      filters.and(userIsMemberOfTheSpaceOfTheResource(subjectId));
      if (subject.isStudent()) {
        filters.and(
            whenever(resourceIsPublished())
                .then(
                    either(
                        userIsCandidateOfTheAssignmentOfTheResource(subjectId),
                        userIsAdvisorOfTheAssignmentOfTheResource(subjectId))));
      }

    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return filters.build();
  }
}
