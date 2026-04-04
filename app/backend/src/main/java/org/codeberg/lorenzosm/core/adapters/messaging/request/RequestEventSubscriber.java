/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.request;

import static org.codeberg.lorenzosm.core.domain.model.request.RequestType.ASSIGNMENT_PROGRESS_REVIEW;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.UserIdUtils;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.AssignmentProgressReviewRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestAcceptedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestCancelledDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestDeniedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TaskAssignmentRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TeamJoinRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TeamVerificationRequestedDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestStatusDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.RequestResolvedUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.TaskActionRequestedUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.TeamActionRequestedUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.UpdatePayloadMapper;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.application.services.user.UserService;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

public class RequestEventSubscriber {

  private final IdMapper idMapper;
  private final UserIdUtils userIdUtils;
  private final InboxService inboxService;
  private final UpdatePayloadMapper updatePayloadMapper;
  private final AssignmentService assignmentService;
  private final UserService userService;

  // FIXME: don't access repositories directly
  private final RequestRepository requestRepository;
  private final TaskRepository taskRepository;

  @Inject
  RequestEventSubscriber(
      @Nonnull IdMapper idMapper,
      @Nonnull UserIdUtils userIdUtils,
      @Nonnull InboxService inboxService,
      @Nonnull UpdatePayloadMapper updatePayloadMapper,
      @Nonnull AssignmentService assignmentService,
      @Nonnull UserService userService,
      @Nonnull RequestRepository requestRepository,
      @Nonnull TaskRepository taskRepository) {
    this.idMapper = idMapper;
    this.userIdUtils = userIdUtils;
    this.inboxService = inboxService;
    this.updatePayloadMapper = updatePayloadMapper;
    this.assignmentService = assignmentService;
    this.userService = userService;
    this.requestRepository = requestRepository;
    this.taskRepository = taskRepository;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(Aggregates.REQUEST)
        .withSubscriberId("RequestDomainEventSubscriber")
        .onEvent(AssignmentProgressReviewRequestedDto.class, this::dispatchToInbox)
        .onEvent(AssignmentProgressReviewRequestedDto.class, this::markReviewPendingOnAssignment)
        .onEvent(TaskAssignmentRequestedDto.class, this::dispatchToInbox)
        .onEvent(TeamJoinRequestedDto.class, this::dispatchToInbox)
        .onEvent(TeamVerificationRequestedDto.class, this::dispatchToInbox)
        // TODO: lock the team on TeamVerificationRequested (add locked status to Team)
        .onEvent(RequestAcceptedDto.class, this::dispatchToInbox)
        .onEvent(RequestDeniedDto.class, this::dispatchToInbox)
        .onEvent(RequestCancelledDto.class, this::dispatchToInbox)
        .onEvent(RequestCancelledDto.class, this::handleCancellation)
        .build();
  }

  void dispatchToInbox(@Nonnull TaskAssignmentRequestedDto taskAssignmentRequested) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            taskAssignmentRequested.payload().spaceId(), SpaceId::of, SpaceNotFoundException::new);
    dispatchTaskAction(
        taskAssignmentRequested,
        UpdateType.TASK_ASSIGNMENT_REQUESTED,
        taskAssignmentRequested.payload().taskTitle(),
        taskAssignmentRequested.payload().spaceName(),
        userIdUtils.getForOrganizerOfSpace(spaceId));
  }

  void dispatchToInbox(@Nonnull AssignmentProgressReviewRequestedDto progressReviewRequestedDto) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            progressReviewRequestedDto.payload().spaceId(),
            SpaceId::of,
            SpaceNotFoundException::new);

    // FIXME [DRY] duplicated code with AssignmentProgressReviewEventSubscriber (for
    // AssignmentProgressReviewedDto)
    // FIXME [performance] you only need the 'title', yet whole entity is fetched
    // fetch task title
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            progressReviewRequestedDto.payload().assignmentId(),
            AssignmentId::of,
            AssignmentNotFoundException::new);
    final String taskTitle =
        taskRepository
            .findByAssignment(assignmentId, NoLoadStrategy.instance())
            .orElseThrow(TaskNotFoundException::new)
            .getTitle()
            .getText();

    dispatchTaskAction(
        progressReviewRequestedDto,
        UpdateType.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
        taskTitle,
        progressReviewRequestedDto.payload().spaceName(),
        userIdUtils.getForOrganizerOfSpace(spaceId));
  }

  void dispatchToInbox(@Nonnull TeamJoinRequestedDto teamJoinRequested) {
    final TeamId teamId =
        idMapper.toDomainThrowingOnInvalid(
            teamJoinRequested.payload().teamId(), TeamId::of, TeamNotFoundException::new);
    dispatchTeamAction(
        teamJoinRequested,
        UpdateType.TEAM_JOIN_REQUESTED,
        teamJoinRequested.payload().spaceName(),
        userIdUtils.getForLeaderOfTeam(teamId));
  }

  void dispatchToInbox(@Nonnull TeamVerificationRequestedDto teamVerificationRequested) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            teamVerificationRequested.payload().spaceId(),
            SpaceId::of,
            SpaceNotFoundException::new);
    dispatchTeamAction(
        teamVerificationRequested,
        UpdateType.TEAM_VERIFICATION_REQUESTED,
        teamVerificationRequested.payload().spaceName(),
        userIdUtils.getForOrganizerOfSpace(spaceId));
  }

  void dispatchToInbox(@Nonnull RequestAcceptedDto requestAccepted) {
    dispatchToRequester(requestAccepted, RequestStatusDto.ACCEPTED, UpdateType.REQUEST_ACCEPTED);
  }

  void dispatchToInbox(@Nonnull RequestDeniedDto requestDenied) {
    dispatchToRequester(requestDenied, RequestStatusDto.DENIED, UpdateType.REQUEST_DENIED);
  }

  void dispatchToInbox(@Nonnull RequestCancelledDto requestCancelled) {
    dispatchToRequester(requestCancelled, RequestStatusDto.CANCELLED, UpdateType.REQUEST_CANCELLED);
  }

  private void dispatchTaskAction(
      @Nonnull RequestEventDto requestEvent,
      @Nonnull UpdateType updateType,
      @Nonnull String taskTitle,
      @Nonnull String spaceName,
      @Nonnull UserId targetUserId) {
    // fetch user info
    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());

    final String payload =
        updatePayloadMapper.toDomain(
            TaskActionRequestedUpdatePayloadDto.newBuilder()
                .requester(requester)
                .requestId(requestEvent.aggregateId())
                .taskTitle(taskTitle)
                .spaceName(spaceName)
                .build());

    final var createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(updateType)
            .payload(payload)
            .targetUserId(targetUserId)
            .createdAt(requestEvent.timestamp())
            .build();

    inboxService.addUpdate(createUpdateCmd);
  }

  private void dispatchTeamAction(
      @Nonnull RequestEventDto requestEvent,
      @Nonnull UpdateType updateType,
      @Nonnull String spaceName,
      @Nonnull UserId targetId) {
    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());

    final String payload =
        updatePayloadMapper.toDomain(
            TeamActionRequestedUpdatePayloadDto.newBuilder()
                .requester(requester)
                .requestId(requestEvent.aggregateId())
                .spaceName(spaceName)
                .build());

    final var createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(updateType)
            .payload(payload)
            .targetUserId(targetId)
            .createdAt(requestEvent.timestamp())
            .build();

    inboxService.addUpdate(createUpdateCmd);
  }

  private void dispatchToRequester(
      @Nonnull RequestEventDto requestEvent,
      @Nonnull RequestStatusDto status,
      @Nonnull UpdateType updateType) {
    final UserId requesterUserId =
        idMapper.toDomainThrowingOnInvalid(
            requestEvent.payload().requesterUserId(), UserId::of, UserNotFoundException::new);

    // FIXME what is the point of fetching info about the requester if it gets dispatch to them...
    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());

    final RequestId requestId =
        idMapper.toDomainThrowingOnInvalid(
            requestEvent.aggregateId(), RequestId::of, RequestNotFoundException::new);
    final Request request =
        requestRepository
            .findById(Request.class, requestId, Request.LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new RequestNotFoundException(requestId));

    final String payload =
        updatePayloadMapper.toDomain(
            RequestResolvedUpdatePayloadDto.newBuilder()
                .requester(requester)
                .requestId(requestEvent.aggregateId())
                .status(status)
                .spaceId(request.getSpace().getSpaceId().asString())
                .spaceName(request.getSpace().getName().getText())
                .build());

    final var createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(updateType)
            .payload(payload)
            .targetUserId(requesterUserId)
            .createdAt(requestEvent.timestamp())
            .build();

    inboxService.addUpdate(createUpdateCmd);
  }

  private @Nonnull UserSummaryDto fetchUserSummary(@Nonnull String userIdString) {
    final UserId userId =
        idMapper.toDomainThrowingOnInvalid(userIdString, UserId::of, UserNotFoundException::new);
    return userService.getUserSummary(new GetUserQuery(userId));
  }

  void markReviewPendingOnAssignment(
      @Nonnull AssignmentProgressReviewRequestedDto progressReviewRequested) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            progressReviewRequested.payload().assignmentId(),
            AssignmentId::of,
            AssignmentNotFoundException::new);
    final RequestId requestId =
        idMapper.toDomainThrowingOnInvalid(
            progressReviewRequested.aggregateId(), RequestId::of, RequestNotFoundException::new);
    assignmentService.setPendingReview(assignmentId, requestId);
  }

  void handleCancellation(@Nonnull RequestCancelledDto requestCancelled) {
    final RequestId requestId =
        idMapper.toDomainThrowingOnInvalid(
            requestCancelled.aggregateId(), RequestId::of, RequestNotFoundException::new);
    final Request request =
        requestRepository
            .findById(Request.class, requestId, NoLoadStrategy.instance())
            .orElseThrow(() -> new RequestNotFoundException(requestId));
    if (request.getType() == ASSIGNMENT_PROGRESS_REVIEW) {
      final var progressReviewRequest = (AssignmentProgressReviewRequest) request;
      assignmentService.removePendingReview(progressReviewRequest.getAssignmentId());
    }
  }
}
