/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsTheOrganizerOfTheSpaceOfTheAssignment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.assignmentOfTheProgressReviewIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.progressReviewIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.userIsAdvisorOfTheAssignmentOfTheProgressReview;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.userIsCandidateOfTheAssignmentOfTheProgressReview;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.userIsMemberOfTheSpaceOfTheProgressReview;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.userIsOrganizerOfTheSpaceOfTheProgressReview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentProgressReviewService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class AssignmentProgressReviewAuthorizationService {

  private final UserIdentity subject;
  private final AuthzUtils authzUtils;
  private final AssignmentService assignmentService;
  private final AssignmentProgressReviewService progressReviewService;

  @Inject
  AssignmentProgressReviewAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull AssignmentService assignmentService,
      @Nonnull AssignmentProgressReviewService progressReviewService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.assignmentService = assignmentService;
    this.progressReviewService = progressReviewService;
  }

  void authorizeProgressReviewCreation(@Nonnull AssignmentIdExt assignmentId) {
    doAuthorizeProgressReviewCreation(assignmentId);
  }

  @Nonnull
  AssignmentProgressReviewFetchQuery authorizeProgressReviewFetchQuery(
      @Nonnull AssignmentProgressReviewFetchQuery query) {
    if (!progressReviewService.existsToSatisfy(
        progressReviewIdIs(query.progressReviewId()).and(getAuthorizationFilters()))) {
      throw AssignmentProgressReviewException.ofNotFound(query.progressReviewId());
    }
    return query;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  public @Nonnull AuthzCapability isProgressReviewCreationAuthorized(
      @Nonnull AssignmentIdExt assignmentId) {
    return AuthzCapability.fromAuthzAssertion(
        () -> doAuthorizeProgressReviewCreation(assignmentId));
  }

  // write policy
  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private void doAuthorizeProgressReviewCreation(@Nonnull AssignmentIdExt assignmentId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!assignmentService.existsToSatisfy(
        assignmentIdIs(assignmentId).and(userIsTheOrganizerOfTheSpaceOfTheAssignment(subjectId)))) {
      throw new ForbiddenException();
    }
  }

  // read policy
  public @Nonnull Specification<AssignmentProgressReview> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsOrganizerOfTheSpaceOfTheProgressReview(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheProgressReview(subjectId)
          .and(
              whenever(assignmentOfTheProgressReviewIsNotPublished())
                  .then(
                      either(
                          userIsCandidateOfTheAssignmentOfTheProgressReview(subjectId),
                          userIsAdvisorOfTheAssignmentOfTheProgressReview(subjectId))));
    } else {
      throw new ForbiddenException();
    }
  }
}
