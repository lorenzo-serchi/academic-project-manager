/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAdvising;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Optional;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AssignmentProgressReviewDomainService;

@Dependent
public class AssignmentProgressReviewRequestDomainService {

  // Domain Assertion
  private static final BiDomainAssertion<AssignmentProgressReviewRequest, SpaceMember> accepting =
      (request, reviewer, runner) ->
          RequestDomainService.reviewerIsOrganizer.assertFor(request, reviewer);

  private static final BiDomainAssertion<AssignmentProgressReviewRequest, SpaceMember> denying =
      (request, reviewer, runner) ->
          RequestDomainService.reviewerIsOrganizer.assertFor(request, reviewer);

  private final AssignmentRepository assignmentRepository;
  private final RequestDomainService requestDomainService;
  private final RequestRepository requestRepository;
  private final AssignmentProgressReviewDomainService assignmentProgressReviewDomainService;

  @Inject
  public AssignmentProgressReviewRequestDomainService(
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull RequestRepository requestRepository,
      @Nonnull AssignmentProgressReviewDomainService assignmentProgressReviewDomainService) {
    this.assignmentRepository = assignmentRepository;
    this.requestDomainService = requestDomainService;
    this.requestRepository = requestRepository;
    this.assignmentProgressReviewDomainService = assignmentProgressReviewDomainService;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} is expected to be loaded with its {@code team} and {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  public AssignmentProgressReviewRequest createAssignmentProgressReviewRequest(
      @Nonnull Assignment assignment,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    getCreatingAssertion().assertFor(assignment, requester);
    final AssignmentProgressReviewRequest request =
        RequestFactory.initializeAssignmentProgressReviewRequest(
            assignment, message, requester, now);
    requestRepository.add(request);
    return request;
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, {@code requester}, and
   *       its {@code assignment}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public Optional<AssignmentProgressReview> reviewAssignmentProgressReviewRequest(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull ProgressReviewMessage progressReviewMessage,
      @Nonnull AssignmentProgress updatedProgress,
      @Nonnull Instant now) {
    final AssignmentProgressReview assignmentProgressReview;
    if (accepted) {
      accepting.assertFor(request, reviewer);
      assignmentProgressReview =
          AssignmentProgressReviewFactory.initializeProgressReview(
              request.getAssignment(), progressReviewMessage, updatedProgress, now);
      request.accept(reviewer, assignmentProgressReview, now);
    } else {
      denying.assertFor(request, reviewer);
      requestDomainService.denyRequest(request, reviewer, reasonOfDenial, now);
      assignmentProgressReview = null;
    }
    return Optional.ofNullable(assignmentProgressReview);
  }

  @Nonnull
  BiDomainAssertion<AssignmentProgressReviewRequest, SpaceMember> getAcceptingAssertion() {
    return accepting;
  }

  @Nonnull
  BiDomainAssertion<AssignmentProgressReviewRequest, SpaceMember> getDenyingAssertion() {
    return denying;
  }

  private @Nonnull BiDomainAssertion<Assignment, SpaceMember> getCreatingAssertion() {
    return (assignment, requester, runner) -> {
      assignmentProgressReviewDomainService
          .getProgressReviewCreationAssertion()
          .runWith(assignment, runner);
      if (!assignment.getTeam().getLeaderUserId().equals(requester.getUserId())
          && !assignmentRepository.exists(
              userIsAdvising(requester.getUserId()).and(assignmentIs(assignment)))) {
        runner.addException(RequestException::ofOnlyLeaderOrAdvisorsCanRequestReviews);
      }
    };
  }
}
