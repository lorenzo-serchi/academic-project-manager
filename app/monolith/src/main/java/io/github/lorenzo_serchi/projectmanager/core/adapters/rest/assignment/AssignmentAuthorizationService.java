/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAdvising;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAssignedCandidate;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsMemberOfSpaceOfAssignment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsTheOrganizerOfTheSpaceOfTheAssignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.AssignmentProgressReviewAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.TopicAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class AssignmentAuthorizationService {

  private final AssignmentProgressReviewAuthorizationService progressReviewAuthzService;
  private final TopicAuthorizationService topicAuthorizationService;
  private final AssignmentService assignmentService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  AssignmentAuthorizationService(
      @Nonnull AssignmentProgressReviewAuthorizationService progressReviewAuthzService,
      @Nonnull TopicAuthorizationService topicAuthorizationService,
      @Nonnull UserIdentity subject,
      @Nonnull AssignmentService assignmentService,
      @Nonnull AuthzUtils authzUtils) {
    this.progressReviewAuthzService = progressReviewAuthzService;
    this.topicAuthorizationService = topicAuthorizationService;
    this.assignmentService = assignmentService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeAssignmentUpdate(@Nonnull AssignmentDto assignment) {
    return doAuthorizeAssignmentWrite(AssignmentIdExt.of(assignment.id()));
  }

  void authorizeAssignmentTomstoning(@Nonnull AssignmentIdExt assignmentId) {
    doAuthorizeAssignmentWrite(assignmentId);
  }

  void authorizeAdvisorAssignment(@Nonnull AdvisorAssignmentCommand command) {
    doAuthorizeAssignmentWrite(command.assignmentId());
  }

  @Nonnull
  AssignmentFetchQuery authorizeAssignmentFetchQuery(@Nonnull AssignmentFetchQuery query) {
    if (!assignmentService.existsToSatisfy(
        assignmentIdIs(query.assignmentId()).and(getAuthorizationFilters()))) {
      throw AssignmentException.ofNotFound(query.assignmentId());
    }
    return query;
  }

  @Nonnull
  AssignmentListQuery authorizeAssignmentListQuery(@Nonnull AssignmentListQuery query) {
    return AssignmentListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  /** <strong>Performance note</strong>: 0-2 queries are performed */
  @Nonnull
  AssignmentCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull AssignmentDto assignment) {
    final AssignmentIdExt assignmentId = AssignmentIdExt.of(assignment.id());
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeAssignmentWrite(AssignmentIdExt.of(assignment.id())));
    return new AssignmentCapabilities<>(
        progressReviewAuthzService.isProgressReviewCreationAuthorized(assignmentId),
        topicAuthorizationService.isTopicCreationAuthorized(),
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability);
  }

  // write policy
  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private @Nonnull UserIdExt doAuthorizeAssignmentWrite(@Nonnull AssignmentIdExt assignmentId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!assignmentService.existsToSatisfy(
        assignmentIdIs(assignmentId).and(userIsTheOrganizerOfTheSpaceOfTheAssignment(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  // read policy
  private @Nonnull Specification<Assignment> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsTheOrganizerOfTheSpaceOfTheAssignment(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfSpaceOfAssignment(subjectId)
          .and(
              whenever(
                  assignmentIsNotPublished()
                      .then(
                          either(userIsAssignedCandidate(subjectId), userIsAdvising(subjectId)))));
    } else {
      throw new ForbiddenException();
    }
  }
}
