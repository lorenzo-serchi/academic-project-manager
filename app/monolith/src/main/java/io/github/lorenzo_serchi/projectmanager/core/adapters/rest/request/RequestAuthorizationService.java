/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requestIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requesterHasUserId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.reviewerHasUserId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.typeOfTheRequestIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.typeOfTheRequestIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.userIsOrganizerOfTheSpaceOfTheRequest;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.AssignmentProgressReviewRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.RequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TaskAssignmentRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamJoinRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamVerificationRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.services.RequestService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class RequestAuthorizationService {

  private static final Set<RequestType> STUDENT_REQUEST_TYPES_CREATION_AUTHORIZED =
      Set.of(
          RequestType.ASSIGNMENT_PROGRESS_REVIEW,
          RequestType.TASK_ASSIGNMENT,
          RequestType.TEAM_JOIN,
          RequestType.TEAM_VERIFICATION);
  private static final Set<RequestType> PROFESSOR_REQUEST_TYPES_CREATION_AUTHORIZED = emptySet();

  private final RequestService requestService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  RequestAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull RequestService requestService,
      @Nonnull AuthzUtils authzUtils) {
    this.requestService = requestService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeRequestCreation(@Nonnull RequestCreationReq creationReq) {
    return doAuthorizeRequestCreation(
        switch (creationReq) {
          case AssignmentProgressReviewRequestCreationReq ignored ->
              RequestType.ASSIGNMENT_PROGRESS_REVIEW;
          case TaskAssignmentRequestCreationReq ignored -> RequestType.TASK_ASSIGNMENT;
          case TeamJoinRequestCreationReq ignored -> RequestType.TEAM_JOIN;
          case TeamVerificationRequestCreationReq ignored -> RequestType.TEAM_VERIFICATION;
        });
  }

  @Nonnull
  UserIdExt authorizeRequestReview() {
    return doAuthorizeRequestWrite();
  }

  @Nonnull
  RequestFetchQuery authorizeRequestFetchQuery(@Nonnull RequestFetchQuery query) {
    if (!requestService.existsToSatisfy(
        requestIdIs(query.requestId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  RequestListQuery authorizeRequestListQuery(@Nonnull RequestListQuery query) {
    return RequestListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isRequestCreationAuthorized(@Nonnull RequestType requestType) {
    return AuthzCapability.fromAuthzAssertion(() -> doAuthorizeRequestCreation(requestType));
  }

  @Nonnull
  RequestCapabilities<AuthzCapability> getAuthzCapabilities() {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(this::doAuthorizeRequestWrite);
    return new RequestCapabilities<>(writeCapability, writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeRequestCreation(@Nonnull RequestType requestType) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent() && !subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (subject.isProfessor()
        && !PROFESSOR_REQUEST_TYPES_CREATION_AUTHORIZED.contains(requestType)) {
      throw new ForbiddenException();
    }
    if (subject.isStudent() && !STUDENT_REQUEST_TYPES_CREATION_AUTHORIZED.contains(requestType)) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAuthorizeRequestWrite() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent() && !subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  // read policy
  private @Nonnull Specification<Request> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsOrganizerOfTheSpaceOfTheRequest(subjectId)
          .and(
              typeOfTheRequestIsIn(
                  RequestType.ASSIGNMENT_PROGRESS_REVIEW,
                  RequestType.TASK_ASSIGNMENT,
                  RequestType.TEAM_VERIFICATION));
    } else if (subject.isStudent()) {
      return whenever(typeOfTheRequestIs(RequestType.TEAM_JOIN))
          .then(requesterHasUserId(subjectId).or(reviewerHasUserId(subjectId)))
          .and(
              whenever(
                      typeOfTheRequestIsIn(
                          RequestType.ASSIGNMENT_PROGRESS_REVIEW,
                          RequestType.TASK_ASSIGNMENT,
                          RequestType.TEAM_VERIFICATION))
                  .then(requesterHasUserId(subjectId)));
    } else {
      throw new ForbiddenException();
    }
  }
}
