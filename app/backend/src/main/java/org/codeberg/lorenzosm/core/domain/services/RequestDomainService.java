/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReview;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewFactory;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestFactory;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestException;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestExistsException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class RequestDomainService {

  private final TeamRepository teamRepository;
  private final TaskRepository taskRepository;
  private final AssignmentRepository assignmentRepository;
  private final RequestRepository requestRepository;
  private final AssignmentDomainService assignmentDomainService;
  private final TeamDomainService teamDomainService;

  @Inject
  public RequestDomainService(
      @Nonnull TeamRepository teamRepository,
      @Nonnull TaskRepository taskRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull RequestRepository requestRepository,
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull TeamDomainService teamDomainService) {
    this.teamRepository = teamRepository;
    this.taskRepository = taskRepository;
    this.assignmentRepository = assignmentRepository;
    this.requestRepository = requestRepository;
    this.assignmentDomainService = assignmentDomainService;
    this.teamDomainService = teamDomainService;
  }

  public TeamVerificationRequest createTeamVerificationRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team) {
    if (!team.getLeaderUserId().equals(requester.getUserId())) {
      throw RequestException.ofOnlyLeaderCanRequestTeamVerification();
    }
    if (team.isVerified()) {
      throw RequestException.ofTeamAlreadyVerified();
    }
    if (requestRepository.isPendingTeamVerificationRequest(team.getTeamId())) {
      throw RequestExistsException.ofAlreadyPending();
    }
    return RequestFactory.initializeTeamVerificationRequest(
        space, message, requester, team.getTeamId());
  }

  public void reviewTeamVerificationRequest(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial) {
    assertReviewerIsOrganizerOfSpaceOfRequest(reviewer, request);
    if (!accepted) {
      denyRequest(request, reviewer, reasonOfDenial);
    }
    final Team team =
        teamRepository
            .findById(request.getTeamId(), NoLoadStrategy.instance())
            .orElseThrow(RequestException::ofUnreviewableRequestDueToViolatedInvariant);
    team.verify();
    request.accept(reviewer);
  }

  public boolean isTaskRequestableByUser(@Nonnull Task task, @Nullable UserId userId) {
    if (userId == null) return false;
    try {
      assignmentDomainService.assertAssignability(task, userId);
    } catch (AssignmentException e) {
      return false;
    }
    return true;
  }

  public TaskAssignmentRequest createTaskAssignmentRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Task task,
      @Nonnull Team team) {
    assignmentDomainService.assertAssignability(task, team, emptySet());
    if (task.isDrafted() && !task.getCreatorUserId().equals(requester.getUserId())) {
      throw RequestException.ofOnlyDraftedTaskCreatorCanRequestAssignment();
    }
    if (!team.getLeaderUserId().equals(requester.getUserId())) {
      throw RequestException.ofOnlyLeaderCanRequestTaskAssignment();
    }
    if (requestRepository.isPendingTaskAssignmentRequest(team.getTeamId())) {
      throw RequestExistsException.ofAlreadyPending();
    }
    return RequestFactory.initializeTaskAssignmentRequest(
        space, message, requester, team.getTeamId(), task.getTaskId(), task.getTitle());
  }

  public Optional<Assignment> reviewTaskAssignmentRequest(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Set<SpaceMember> advisors) {
    assertReviewerIsOrganizerOfSpaceOfRequest(reviewer, request);
    final Assignment assignment;
    if (!accepted) {
      denyRequest(request, reviewer, reasonOfDenial);
      assignment = null;
    } else {
      final Task task =
          taskRepository
              .findById(request.getTaskId(), NoLoadStrategy.instance())
              .orElseThrow(RequestException::ofUnreviewableRequestDueToViolatedInvariant);
      final Team team =
          teamRepository
              .findById(request.getTeamId(), NoLoadStrategy.instance())
              .orElseThrow(RequestException::ofUnreviewableRequestDueToViolatedInvariant);
      assignment = assignmentDomainService.assignTask(task, team, advisors);
      request.accept(reviewer, assignment.getAssignmentId());
    }
    return Optional.ofNullable(assignment);
  }

  public AssignmentProgressReviewRequest createAssignmentProgressReviewRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Assignment assignment) {
    if (assignment.hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    if (!assignment.getTeam().getLeaderUserId().equals(requester.getUserId())
        && !assignmentRepository.isAssignedAdvisor(
            assignment.getAssignmentId(), requester.getUserId())) {
      throw RequestException.ofOnlyLeaderOrAdvisorsCanRequestReviews();
    }
    if (requestRepository.isPendingAssignmentProgressReviewRequest(assignment.getAssignmentId())) {
      throw RequestExistsException.ofAlreadyPending();
    }
    return RequestFactory.initializeAssignmentProgressReviewRequest(
        space, message, requester, assignment.getAssignmentId());
  }

  public Optional<AssignmentProgressReview> reviewAssignmentProgressReviewRequest(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull ProgressReviewMessage progressReviewMessage,
      @Nonnull AssignmentProgress updatedProgress) {
    assertReviewerIsOrganizerOfSpaceOfRequest(reviewer, request);
    final AssignmentProgressReview assignmentProgressReview;
    if (!accepted) {
      denyRequest(request, reviewer, reasonOfDenial);
      assignmentProgressReview = null;
    } else {
      final Assignment assignment =
          assignmentRepository
              .findById(request.getAssignmentId(), NoLoadStrategy.instance())
              .orElseThrow(RequestException::ofUnreviewableRequestDueToViolatedInvariant);
      assignmentProgressReview =
          AssignmentProgressReviewFactory.initializeProgressReview(
              assignment, progressReviewMessage, updatedProgress);
      request.accept(reviewer, progressReviewMessage, updatedProgress);
    }
    return Optional.ofNullable(assignmentProgressReview);
  }

  public TeamJoinRequest createTeamJoinRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team,
      boolean publishingConsent) {
    teamDomainService.assertCanJoinTeam(team, requester, publishingConsent);
    if (requestRepository.isPendingTeamJoinRequest(
        team.getTeamId(), requester.getSpaceMemberId())) {
      throw RequestExistsException.ofAlreadyPending();
    }
    return RequestFactory.initializeTeamJoinRequest(
        space, message, requester, team.getTeamId(), publishingConsent);
  }

  public void reviewTeamJoinRequest(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial) {
    if (!accepted) {
      denyRequest(request, reviewer, reasonOfDenial);
    }
    final Team team =
        teamRepository
            .findById(request.getTeamId(), NoLoadStrategy.instance())
            .orElseThrow(RequestException::ofUnreviewableRequestDueToViolatedInvariant);
    if (!reviewer.getUserId().equals(team.getLeaderUserId())) {
      throw RequestException.ofOnlyTeamLeaderCanReviewTheRequest();
    }
    teamDomainService.addCollaborator(team, request.getRequester(), request.getPublishingConsent());
    request.accept(reviewer);
  }

  public void cancelRequest(@Nonnull Request request) {
    request.cancel();
  }

  private void assertReviewerIsOrganizerOfSpaceOfRequest(
      @Nonnull SpaceMember reviewer, @Nonnull Request request) {
    if (!reviewer.getSpace().equals(request.getSpace())
        && reviewer.getRole() != SpaceRole.ORGANIZER) {
      throw RequestException.ofOnlyOrganizerCanReviewTheRequest();
    }
  }

  private void denyRequest(
      @Nonnull Request request,
      @Nonnull SpaceMember reviewer,
      @Nullable RequestMessage reasonOfDenial) {
    if (reasonOfDenial == null) {
      throw RequestException.ofReasonOfDenialIsMandatory();
    }
    request.deny(reviewer, reasonOfDenial);
  }
}
