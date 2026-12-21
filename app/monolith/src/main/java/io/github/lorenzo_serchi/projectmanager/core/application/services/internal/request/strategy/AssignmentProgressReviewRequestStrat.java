/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal.request.strategy;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberHasId;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Clock;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.AssignmentProgressReviewRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.ReviewAssignmentProgressRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.AssignmentProgressReviewRequestDomainService;

// @Unremovable is a Quarkus-specific annotation. It can simply be removed in a standard Jakarta EE
// environment (it is needed as the bean is instantiated manually).
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class AssignmentProgressReviewRequestStrat
    implements RequestHandlingStrategy<
        AssignmentProgressReviewRequestCreationCmd,
        ReviewAssignmentProgressRequestReviewCmd,
        AssignmentProgressReviewRequest> {

  private final Clock clock;
  private final AssignmentRepository assignmentRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final AssignmentProgressReviewRequestDomainService requestDomainService;
  private final AssignmentProgressReviewRepository progressReviewRepository;
  private final AssignmentProgressReviewEventPublisher progressReviewEventPublisher;

  @Inject
  AssignmentProgressReviewRequestStrat(
      @Nonnull Clock clock,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull AssignmentProgressReviewRequestDomainService requestDomainService,
      @Nonnull AssignmentProgressReviewRepository progressReviewRepository,
      @Nonnull AssignmentProgressReviewEventPublisher progressReviewEventPublisher) {
    this.clock = clock;
    this.assignmentRepository = assignmentRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestDomainService = requestDomainService;
    this.progressReviewRepository = progressReviewRepository;
    this.progressReviewEventPublisher = progressReviewEventPublisher;
  }

  @Override
  public @Nonnull Request createRequest(
      @Nonnull AssignmentProgressReviewRequestCreationCmd creationCmd) {
    final Assignment assignment =
        assignmentRepository
            .loadById(
                creationCmd.assignmentId(),
                Loading.with(AssignmentLoadableField.TEAM)
                    .andWith(AssignmentLoadableField.SPACE)
                    .build())
            .orElseThrow(() -> AssignmentException.ofNotFound(creationCmd.assignmentId()));
    final SpaceMember requester =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.requesterUserId())
                    .and(spaceOfTheSpaceMemberHasId(assignment.getSpace().getSpaceId())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(
                () -> SpaceMemberException.ofNotFoundForUser(creationCmd.requesterUserId()));
    return requestDomainService.createAssignmentProgressReviewRequest(
        assignment, creationCmd.message(), requester, clock.instant());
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
  @Override
  public void reviewRequest(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceMember reviewer,
      @Nonnull ReviewAssignmentProgressRequestReviewCmd reviewCmd) {
    requestDomainService
        .reviewAssignmentProgressReviewRequest(
            request,
            reviewer,
            reviewCmd.accepted(),
            reviewCmd.reasonOfDenial(),
            reviewCmd.getProgressReviewMessage(),
            reviewCmd.getUpdatedProgress(),
            clock.instant())
        .ifPresent(
            assignmentProgressReview -> {
              progressReviewRepository.add(assignmentProgressReview);
              progressReviewEventPublisher.publish(assignmentProgressReview.extractDomainEvents());
            });
  }
}
