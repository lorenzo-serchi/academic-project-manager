/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;

@ApplicationScoped
public class RequestDomainService {

  // Domain Assertions
  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   */
  static final BiDomainAssertion<Request, SpaceMember> reviewerIsOrganizer =
      (request, reviewer, runner) -> {
        if (!reviewer.getSpace().equals(request.getSpace())
            || reviewer.getRole() != SpaceRole.ORGANIZER) {
          runner.addException(RequestException::ofOnlyOrganizerCanReviewTheRequest);
        }
      };

  private final AssignmentProgressReviewRequestDomainService progressReviewRequestDomainService;
  private final TaskAssignmentRequestDomainService taskAssignmentRequestDomainService;
  private final TeamJoinRequestDomainService teamJoinRequestDomainService;
  private final TeamVerificationRequestDomainService teamVerificationRequestDomainService;

  @Inject
  public RequestDomainService(
      @Nonnull AssignmentProgressReviewRequestDomainService progressReviewRequestDomainService,
      @Nonnull TaskAssignmentRequestDomainService taskAssignmentRequestDomainService,
      @Nonnull TeamJoinRequestDomainService teamJoinRequestDomainService,
      @Nonnull TeamVerificationRequestDomainService teamVerificationRequestDomainService) {
    this.progressReviewRequestDomainService = progressReviewRequestDomainService;
    this.taskAssignmentRequestDomainService = taskAssignmentRequestDomainService;
    this.teamJoinRequestDomainService = teamJoinRequestDomainService;
    this.teamVerificationRequestDomainService = teamVerificationRequestDomainService;
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester}.
   */
  public void cancelRequest(@Nonnull Request request, @Nonnull Instant now) {
    request.cancel(now);
  }

  public @Nonnull DomainCapability canAcceptRequest(
      @Nonnull Request request, @Nullable SpaceMember reviewer) {
    return reviewer == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(Request.accepting, request)
            .and(
                switch (request.getType()) {
                  case ASSIGNMENT_PROGRESS_REVIEW ->
                      DomainCapability.fromDomainAssertion(
                          progressReviewRequestDomainService.getAcceptingAssertion(),
                          (AssignmentProgressReviewRequest) request,
                          reviewer);
                  case TEAM_JOIN ->
                      DomainCapability.fromDomainAssertion(
                          teamJoinRequestDomainService.getAcceptingAssertion(),
                          (TeamJoinRequest) request,
                          reviewer);
                  case TASK_ASSIGNMENT ->
                      DomainCapability.fromDomainAssertion(
                          taskAssignmentRequestDomainService.getAcceptingAssertion(),
                          (TaskAssignmentRequest) request,
                          reviewer);
                  case TEAM_VERIFICATION ->
                      DomainCapability.fromDomainAssertion(
                          teamVerificationRequestDomainService.getAcceptingAssertion(),
                          (TeamVerificationRequest) request,
                          reviewer);
                });
  }

  public @Nonnull DomainCapability canDenyRequest(
      @Nonnull Request request, @Nullable SpaceMember reviewer) {
    return reviewer == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(Request.denying, request)
            .and(
                switch (request.getType()) {
                  case ASSIGNMENT_PROGRESS_REVIEW ->
                      DomainCapability.fromDomainAssertion(
                          progressReviewRequestDomainService.getDenyingAssertion(),
                          (AssignmentProgressReviewRequest) request,
                          reviewer);
                  case TEAM_JOIN ->
                      DomainCapability.fromDomainAssertion(
                          teamJoinRequestDomainService.getDenyingAssertion(),
                          (TeamJoinRequest) request,
                          reviewer);
                  case TASK_ASSIGNMENT ->
                      DomainCapability.fromDomainAssertion(
                          taskAssignmentRequestDomainService.getDenyingAssertion(),
                          (TaskAssignmentRequest) request,
                          reviewer);
                  case TEAM_VERIFICATION ->
                      DomainCapability.fromDomainAssertion(
                          teamVerificationRequestDomainService.getDenyingAssertion(),
                          (TeamVerificationRequest) request,
                          reviewer);
                });
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester}
   */
  void denyRequest(
      @Nonnull Request request,
      @Nonnull SpaceMember reviewer,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Instant now) {
    request.deny(reviewer, reasonOfDenial, now);
  }
}
