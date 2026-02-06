/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.strategy;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.mappers.request.AssignmentProgressReviewRequestMapper;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewRepository;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class AssignmentProgressReviewRequestStrat
    implements RequestHandlingStrategy<
        CreateAssignmentProgressReviewRequestCmd,
        ReviewAssignmentProgressReviewRequestCmd,
        AssignmentProgressReviewRequest> {

  private final AssignmentRepository assignmentRepository;
  private final AssignmentProgressReviewRequestMapper requestMapper;
  private final SpaceMemberRepository spaceMemberRepository;
  private final RequestDomainService requestDomainService;
  private final RequestRepository requestRepository;
  private final RequestEventPublisher eventPublisher;
  private final AssignmentProgressReviewRepository progressReviewRepository;
  private final AssignmentProgressReviewEventPublisher progressReviewEventPublisher;

  @Inject
  AssignmentProgressReviewRequestStrat(
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentProgressReviewRequestMapper requestMapper,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestEventPublisher eventPublisher,
      @Nonnull AssignmentProgressReviewRepository progressReviewRepository,
      @Nonnull AssignmentProgressReviewEventPublisher progressReviewEventPublisher) {
    this.assignmentRepository = assignmentRepository;
    this.requestMapper = requestMapper;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestDomainService = requestDomainService;
    this.requestRepository = requestRepository;
    this.eventPublisher = eventPublisher;
    this.progressReviewRepository = progressReviewRepository;
    this.progressReviewEventPublisher = progressReviewEventPublisher;
  }

  @Override
  public @Nonnull RequestDto createRequest(
      @Nonnull CreateAssignmentProgressReviewRequestCmd createCmd) {
    final Assignment assignment =
        assignmentRepository
            .findById(createCmd.assignmentId(), LoadStrategy.LOAD_WITH_TEAM_AND_SPACE)
            .orElseThrow(() -> new AssignmentNotFoundException(createCmd.assignmentId()));
    final Space space = assignment.getTeam().getSpace();
    final SpaceMember requester =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCmd.requesterUserId(),
                assignment.getSpaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final AssignmentProgressReviewRequest request =
        requestDomainService.createAssignmentProgressReviewRequest(
            space, createCmd.message(), requester, assignment);

    requestRepository.add(request);

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(
        request, request.getSpace().getSpaceId(), requester.getUser(), null);
  }

  @Override
  public @Nonnull RequestDto getRequest(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser) {
    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }

  @Override
  public @Nonnull RequestDto reviewRequest(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull ReviewAssignmentProgressReviewRequestCmd reviewCmd) {
    requestDomainService
        .reviewAssignmentProgressReviewRequest(
            request,
            reviewer,
            reviewCmd.accepted(),
            reviewCmd.reasonOfDenial(),
            reviewCmd.getProgressReviewMessage(),
            reviewCmd.getUpdatedProgress())
        .ifPresent(
            assignmentProgressReview -> {
              progressReviewRepository.add(assignmentProgressReview);
              progressReviewEventPublisher.publish(assignmentProgressReview.extractDomainEvents());
            });

    eventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }
}
