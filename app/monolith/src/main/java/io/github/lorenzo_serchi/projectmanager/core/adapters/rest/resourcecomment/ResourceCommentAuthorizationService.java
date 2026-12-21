/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.commentIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.commentIsCreatedBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.commentIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.userIsAdvisorOfTheAssignmentOfTheComment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.userIsCandidateOfTheAssignmentOfTheComment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.userIsMemberOfTheSpaceOfTheComment;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceCommentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class ResourceCommentAuthorizationService {

  private final UserIdentity subject;
  private final AuthzUtils authzUtils;
  private final ResourceCommentService resourceCommentService;

  @Inject
  ResourceCommentAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull ResourceCommentService resourceCommentService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.resourceCommentService = resourceCommentService;
  }

  @Nonnull
  UserIdExt authorizeCommentCreation() {
    return doAuthorizeCreation();
  }

  @Nonnull
  UserIdExt authorizeCommentUpdate(@Nonnull ResourceCommentDto comment) {
    return doAuthorizeCommentWrite(ResourceCommentIdExt.of(comment.id()), comment.creator());
  }

  void authorizeCommentTombstoning(@Nonnull ResourceCommentIdExt commentId) {
    doAuthorizeCommentWrite(commentId, null);
  }

  @Nonnull
  ResourceCommentFetchQuery authorizeCommentFetchQuery(@Nonnull ResourceCommentFetchQuery query) {
    if (!resourceCommentService.existsToSatisfy(
        commentIdIs(query.commentId()).and(getAuthorizationFilters()))) {
      throw ResourceCommentException.ofNotFound(query.commentId());
    }
    return query;
  }

  @Nonnull
  ResourceCommentListQuery authorizeCommentListQuery(@Nonnull ResourceCommentListQuery query) {
    return ResourceCommentListQuery.newBuilder(query)
        .andFilterBy(getAuthorizationFilters())
        .build();
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  @Nonnull
  ResourceCommentCapabilities<AuthzCapability> getAuthzCapabilities(
      ResourceCommentDto resourceComment) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () ->
                doAuthorizeCommentWrite(
                    ResourceCommentIdExt.of(resourceComment.id()), resourceComment.creator()));
    return new ResourceCommentCapabilities<>(writeCapability, writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAuthorizeCommentWrite(
      @Nonnull ResourceCommentIdExt commentId, @Nullable SpaceMemberDto commentCreator) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    if (commentCreator != null) {
      if (!subject.hasId(Objects.requireNonNull(commentCreator.user()).get().id())) {
        throw new ForbiddenException();
      } else {
        if (!resourceCommentService.existsToSatisfy(
            commentIdIs(commentId).and(commentIsCreatedBy(subjectId)))) {
          throw new ForbiddenException();
        }
      }
    }
    return subjectId;
  }

  // read policy
  // FIXME [maintainability] [security] same read policy as the read policy for resource
  private @Nonnull Specification<ResourceComment> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheComment(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheComment(subjectId)
          .and(
              whenever(commentIsNotPublished())
                  .then(
                      either(
                          userIsCandidateOfTheAssignmentOfTheComment(subjectId),
                          userIsAdvisorOfTheAssignmentOfTheComment(subjectId))));
    } else {

      throw new ForbiddenException();
    }
  }
}
