/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsAdvisorOfTheAssignmentOfTheResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsCandidateOfTheAssignmentOfTheResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsMemberOfTheSpaceOfTheResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsOrganizerOfTheSpaceOfTheResource;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.FileDownloadQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class ResourceAuthorizationService {

  private final ResourceService resourceService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  ResourceAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull ResourceService resourceService,
      @Nonnull AuthzUtils authzUtils) {
    this.resourceService = resourceService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeResourceCreation() {
    return doAuthorizeResourceCreation();
  }

  @Nonnull
  FileDownloadQuery authorizeFileDownload(@Nonnull FileDownloadQuery query) {
    if (!resourceService.existsToSatisfy(
        resourceIdIs(query.resourceId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  UserIdExt authorizeResourceUpdate(@Nonnull ResourceDto resource) {
    return doAuthorizeResourceWrite(
        ResourceIdExt.of(resource.id()),
        resource.creator() != null ? resource.creator().get() : null);
  }

  void authorizeResourceLabelAssignment(@Nonnull ResourceLabelAssignmentCommand command) {
    doAuthorizeResourceLabelsChange(command.resourceId());
  }

  void authorizeResourceLabelRemoval(@Nonnull ResourceLabelAssignmentCommand command) {
    doAuthorizeResourceLabelsChange(command.resourceId());
  }

  @Nonnull
  UserIdExt authorizeResourceTombstoning(@Nonnull ResourceIdExt resourceId) {
    return doAuthorizeResourceWrite(resourceId, null);
  }

  @Nonnull
  ResourceFetchQuery authorizeResourceFetchQuery(@Nonnull ResourceFetchQuery query) {
    if (!resourceService.existsToSatisfy(
        resourceIdIs(query.resourceId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  ResourceListQuery authorizeResourceListQuery(@Nonnull ResourceListQuery query) {
    return ResourceListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  /** <strong>Performance note</strong>: 0-2 queries are performed. */
  @Nonnull
  ResourceCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull ResourceIdExt resourceId) {
    return doGetAuthzCapabilities(resourceId, null);
  }

  /** <strong>Performance note</strong>: 0-2 queries are performed. */
  @Nonnull
  ResourceCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull ResourceDto resource) {
    return doGetAuthzCapabilities(
        ResourceIdExt.of(resource.id()),
        resource.creator() != null ? resource.creator().get() : null);
  }

  private @Nonnull ResourceCapabilities<AuthzCapability> doGetAuthzCapabilities(
      @Nonnull ResourceIdExt resourceId, @Nullable SpaceMemberDto resourceCreator) {
    final AuthzCapability writeCapability =
        resourceCreator != null
            ? AuthzCapability.fromAuthzAssertion(
                () -> doAuthorizeResourceWrite(resourceId, resourceCreator))
            : AuthzCapability.fromAuthzAssertion(() -> doAuthorizeResourceWrite(resourceId, null));
    final AuthzCapability labelsChangeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeResourceLabelsChange(resourceId));
    return new ResourceCapabilities<>(
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        labelsChangeCapability,
        labelsChangeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeResourceCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent() && !subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  private @Nonnull UserIdExt doAuthorizeResourceWrite(
      @Nonnull ResourceIdExt resourceId, @Nullable SpaceMemberDto resourceCreator) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    if (resourceCreator != null) {
      if (!subject.hasId(Objects.requireNonNull(resourceCreator.user()).get().id())) {
        throw new ForbiddenException();
      }
    } else {
      if (!resourceService.existsToSatisfy(
          resourceIdIs(resourceId).and(resourceIsCreatedBy(subjectId)))) {
        throw new ForbiddenException();
      }
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private void doAuthorizeResourceLabelsChange(@Nonnull ResourceIdExt resourceId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!resourceService.existsToSatisfy(
        resourceIdIs(resourceId).and(userIsOrganizerOfTheSpaceOfTheResource(subjectId)),
        Tombstoned.INCLUDE)) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<Resource> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheResource(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheResource(subjectId)
          .and(
              whenever(resourceIsNotPublished())
                  .then(
                      either(
                          userIsCandidateOfTheAssignmentOfTheResource(subjectId),
                          userIsAdvisorOfTheAssignmentOfTheResource(subjectId))));
    } else {
      throw new ForbiddenException();
    }
  }
}
