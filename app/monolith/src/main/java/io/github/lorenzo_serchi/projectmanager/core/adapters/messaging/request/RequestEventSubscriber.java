/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request;

public class RequestEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final IdMapper idMapper;
  //  private final UserIdUtils userIdUtils;
  //  private final InboxService inboxService;
  //  private final UpdatePayloadMapper updatePayloadMapper;
  //  private final AssignmentService assignmentService;
  //  private final UserService userService;
  //  private final RequestRepository requestRepository;
  //  private final TaskRepository taskRepository;
  //
  //  @Inject
  //  RequestEventSubscriber(
  //      @Nonnull IdMapper idMapper,
  //      @Nonnull UserIdUtils userIdUtils,
  //      @Nonnull InboxService inboxService,
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper,
  //      @Nonnull AssignmentService assignmentService,
  //      @Nonnull UserService userService,
  //      @Nonnull RequestRepository requestRepository,
  //      @Nonnull TaskRepository taskRepository) {
  //    this.idMapper = idMapper;
  //    this.userIdUtils = userIdUtils;
  //    this.inboxService = inboxService;
  //    this.updatePayloadMapper = updatePayloadMapper;
  //    this.assignmentService = assignmentService;
  //    this.userService = userService;
  //    this.requestRepository = requestRepository;
  //    this.taskRepository = taskRepository;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(Aggregates.REQUEST)
  //        .withSubscriberId("RequestDomainEventSubscriber")
  //        .onEvent(AssignmentProgressReviewRequestedDto.class, this::dispatchToInbox)
  //        .onEvent(AssignmentProgressReviewRequestedDto.class,
  // this::markReviewPendingOnAssignment)
  //        .onEvent(TaskAssignmentRequestedDto.class, this::dispatchToInbox)
  //        .onEvent(TaskAssignmentRequestedDto.class, this::updatePendingRequestsCount)
  //        .onEvent(TeamJoinRequestedDto.class, this::dispatchToInbox)
  //        .onEvent(TeamVerificationRequestedDto.class, this::dispatchToInbox)
  //        .onEvent(RequestAcceptedDto.class, this::dispatchToInbox)
  //        .onEvent(RequestDeniedDto.class, this::dispatchToInbox)
  //        .onEvent(RequestCancelledDto.class, this::dispatchToInbox)
  //        .onEvent(RequestCancelledDto.class, this::handleCancellation)
  //        .build();
  //  }
  //
  //  void dispatchToInbox(@Nonnull TaskAssignmentRequestedDto taskAssignmentRequested) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final TaskId taskId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            taskAssignmentRequested.payload().taskId(), TaskId::of, TaskException::ofNotFound);
  //    final SpaceId spaceId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            taskAssignmentRequested.payload().spaceId(), SpaceId::of,
  // SpaceException::ofNotFound);
  //    dispatchTaskActionToInbox(
  //        taskAssignmentRequested,
  //        UpdateType.TASK_ASSIGNMENT_REQUESTED,
  //        taskAssignmentRequested.payload().taskTitle(),
  //        taskId,
  //        taskAssignmentRequested.payload().spaceName(),
  //        spaceId,
  //        userIdUtils.getForOrganizerOfSpace(spaceId));
  //  }
  //
  //  void updatePendingRequestsCount(@Nonnull TaskAssignmentRequestedDto taskAssignmentRequested) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final TaskId taskId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            taskAssignmentRequested.payload().taskId(), TaskId::of, TaskException::ofNotFound);
  //    final Task task =
  //        taskRepository
  //            .loadById(taskId, NoLoadStrategy.instance(), Tombstoned.EXCLUDE, LockType.NONE)
  //            .orElseThrow(() -> TaskException.ofNotFound(taskId));
  //    final long pendingRequestsCount =
  //        requestRepository.getPendingTaskAssignmentRequests(taskId, Tombstoned.EXCLUDE);
  //    if (task.getPendingRequestsCount() != pendingRequestsCount) {
  //      task.changePendingRequestsCount(pendingRequestsCount);
  //    }
  //  }
  //

  //  void dispatchToInbox(@Nonnull AssignmentProgressReviewRequestedDto progressReviewRequestedDto)
  // {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final SpaceId spaceId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            progressReviewRequestedDto.payload().spaceId(),
  //            SpaceId::of,
  //            SpaceException::ofNotFound);
  //
  //    // FIXME [dry] duplicated code with AssignmentProgressReviewEventSubscriber (for
  //    // AssignmentProgressReviewedDto)
  //    // FIXME [performance] you only need the 'title', yet whole entity is fetched
  //    // fetch task title
  //    final AssignmentId assignmentId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            progressReviewRequestedDto.payload().assignmentId(),
  //            AssignmentId::of,
  //            AssignmentException::ofNotFound);
  //    final String taskTitle =
  //        taskRepository
  //            .loadByAssignment(
  //                assignmentId, NoLoadStrategy.instance(), Tombstoned.EXCLUDE, LockType.NONE)
  //            .orElseThrow(TaskException::ofNotFound)
  //            .getTitle()
  //            .getText();
  //
  //    dispatchTaskActionToInbox(
  //        progressReviewRequestedDto,
  //        UpdateType.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED,
  //        taskTitle,
  //        null,
  //        progressReviewRequestedDto.payload().spaceName(),
  //        spaceId,
  //        userIdUtils.getForOrganizerOfSpace(spaceId));
  //  }
  //
  //  void dispatchToInbox(@Nonnull TeamJoinRequestedDto teamJoinRequested) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final TeamId teamId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            teamJoinRequested.payload().teamId(), TeamId::of, TeamException::ofNotFound);
  //    final SpaceId spaceId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            teamJoinRequested.payload().spaceId(), SpaceId::of, SpaceException::ofNotFound);
  //    dispatchTeamActionToInbox(
  //        teamJoinRequested,
  //        teamId,
  //        spaceId,
  //        UpdateType.TEAM_JOIN_REQUESTED,
  //        teamJoinRequested.payload().spaceName(),
  //        userIdUtils.getForLeaderOfTeam(teamId));
  //  }
  //
  //  void dispatchToInbox(@Nonnull TeamVerificationRequestedDto teamVerificationRequested) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final TeamId teamId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            teamVerificationRequested.payload().teamId(), TeamId::of,
  // TeamException::ofNotFound);
  //    final SpaceId spaceId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            teamVerificationRequested.payload().spaceId(),
  //            SpaceId::of,
  //            SpaceException::ofNotFound);
  //    dispatchTeamActionToInbox(
  //        teamVerificationRequested,
  //        teamId,
  //        spaceId,
  //        UpdateType.TEAM_VERIFICATION_REQUESTED,
  //        teamVerificationRequested.payload().spaceName(),
  //        userIdUtils.getForOrganizerOfSpace(spaceId));
  //  }
  //
  //  void dispatchToInbox(@Nonnull RequestAcceptedDto requestAccepted) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final RequestId requestId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            requestAccepted.aggregateId(), RequestId::of, RequestException::ofNotFound);
  //    final UserId requesterUserId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            requestAccepted.payload().requesterUserId(), UserId::of, UserException::ofNotFound);
  //    if (requestAccepted.payload().type() == RequestTypeDto.TEAM_JOIN) {
  //      // if a request to join a team is accepted => send update to requester
  //      final TeamJoinRequest request =
  //          requestRepository
  //              .loadById(
  //                  TeamJoinRequest.class,
  //                  requestId,
  //                  LoadStrategy.LOAD_WITH_SPACE,
  //                  Tombstoned.EXCLUDE,
  //                  LockType.NONE)
  //              .orElseThrow(() -> RequestException.ofNotFound(requestId));
  //      final String payload =
  //          updatePayloadMapper.toDomain(
  //              TeamPayloadDto.newBuilder()
  //                  .teamId(request.getTeamId().toString())
  //                  .spaceId(request.getSpace().getSpaceId().toString())
  //                  .spaceId(request.getSpace().getSpaceId().toString())
  //                  .spaceName(request.getSpace().getName().getText())
  //                  .build());
  //      final var createUpdateCmd =
  //          UpdateCreationCommand.newBuilder()
  //              .updateType(UpdateType.SUCCESSFULLY_JOINED_TEAM)
  //              .payload(payload)
  //              .targetUserId(requesterUserId)
  //              .createdAt(requestAccepted.timestamp())
  //              .build();
  //      inboxService.addUpdate(createUpdateCmd);
  //    }
  //  }
  //
  //  void dispatchToInbox(@Nonnull RequestDeniedDto requestDenied) {
  //    dispatchToRequesterInbox(requestDenied, RequestStatusDto.DENIED, UpdateType.REQUEST_DENIED);
  //  }
  //
  //  void dispatchToInbox(@Nonnull RequestCancelledDto requestCancelled) {
  //    dispatchToRequesterInbox(
  //        requestCancelled, RequestStatusDto.CANCELLED, UpdateType.REQUEST_CANCELLED);
  //  }
  //
  //  private void dispatchTaskActionToInbox(
  //      @Nonnull RequestEventDto requestEvent,
  //      @Nonnull UpdateType updateType,
  //      @Nonnull String taskTitle,
  //      @Nonnull TaskId taskId,
  //      @Nonnull String spaceName,
  //      @Nonnull SpaceId spaceId,
  //      @Nonnull UserId targetUserId) {
  //    // fetch user info
  //    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());
  //
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            TaskActionRequestedUpdatePayloadDto.newBuilder()
  //                .requester(requester)
  //                .requestId(requestEvent.aggregateId())
  //                .taskTitle(taskTitle)
  //                .taskId(taskId.toString())
  //                .spaceName(spaceName)
  //                .spaceId(spaceId.toString())
  //                .build());
  //
  //    final var createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(updateType)
  //            .payload(payload)
  //            .targetUserId(targetUserId)
  //            .createdAt(requestEvent.timestamp())
  //            .build();
  //
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
  //
  //  private void dispatchTeamActionToInbox(
  //      @Nonnull RequestEventDto requestEvent,
  //      @Nonnull TeamId teamId,
  //      @Nonnull SpaceId spaceId,
  //      @Nonnull UpdateType updateType,
  //      @Nonnull String spaceName,
  //      @Nonnull UserId targetId) {
  //    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            TeamActionRequestedUpdatePayloadDto.newBuilder()
  //                .requester(requester)
  //                .requestId(requestEvent.aggregateId())
  //                .teamId(teamId.toString())
  //                .spaceName(spaceName)
  //                .spaceId(spaceId.toString())
  //                .build());
  //    final var createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(updateType)
  //            .payload(payload)
  //            .targetUserId(targetId)
  //            .createdAt(requestEvent.timestamp())
  //            .build();
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
  //
  //  private void dispatchToRequesterInbox(
  //      @Nonnull RequestEventDto requestEvent,
  //      @Nonnull RequestStatusDto status,
  //      @Nonnull UpdateType updateType) {
  //    final UserId requesterUserId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            requestEvent.payload().requesterUserId(), UserId::of, UserException::ofNotFound);
  //
  //    // FIXME [performance] no point in fetching user information about the requester if the
  // update gets
  //        dispatched to them anyway
  //    final UserSummaryDto requester = fetchUserSummary(requestEvent.payload().requesterUserId());
  //
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final RequestId requestId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            requestEvent.aggregateId(), RequestId::of, RequestException::ofNotFound);
  //    final Request request =
  //        requestRepository
  //            .loadById(
  //                Request.class,
  //                requestId,
  //                Request.LoadStrategy.LOAD_WITH_SPACE,
  //                Tombstoned.EXCLUDE,
  //                LockType.NONE)
  //            .orElseThrow(() -> RequestException.ofNotFound(requestId));
  //
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            RequestResolvedUpdatePayloadDto.newBuilder()
  //                .requester(requester)
  //                .requestId(requestEvent.aggregateId())
  //                .status(status)
  //                .spaceId(request.getSpace().getSpaceId().toString())
  //                .spaceName(request.getSpace().getName().getText())
  //                .build());
  //
  //    final var createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(updateType)
  //            .payload(payload)
  //            .targetUserId(requesterUserId)
  //            .createdAt(requestEvent.timestamp())
  //            .build();
  //
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
  //
  //  private @Nonnull UserSummaryDto fetchUserSummary(@Nonnull String userIdString) {
  //    final UserId userId =
  //        idMapper.toDomainThrowingOnInvalid(userIdString, UserId::of, UserException::ofNotFound);
  //    return userService.getUserSummary(new UserFetchQuery(userId));
  //  }
  //
  //  void markReviewPendingOnAssignment(
  //      @Nonnull AssignmentProgressReviewRequestedDto progressReviewRequested) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final AssignmentId assignmentId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            progressReviewRequested.payload().assignmentId(),
  //            AssignmentId::of,
  //            AssignmentException::ofNotFound);
  //    final RequestId requestId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            progressReviewRequested.aggregateId(), RequestId::of, RequestException::ofNotFound);
  //    assignmentService.setPendingReview(assignmentId, requestId);
  //  }
  //
  //  void handleCancellation(@Nonnull RequestCancelledDto requestCancelled) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final RequestId requestId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            requestCancelled.aggregateId(), RequestId::of, RequestException::ofNotFound);
  //    final Request request =
  //        requestRepository
  //            .loadById(
  //                Request.class,
  //                requestId,
  //                NoLoadStrategy.instance(),
  //                Tombstoned.EXCLUDE,
  //                LockType.NONE)
  //            .orElseThrow(() -> RequestException.ofNotFound(requestId));
  //    if (request.getType() == ASSIGNMENT_PROGRESS_REVIEW) {
  //      final var progressReviewRequest = (AssignmentProgressReviewRequest) request;
  //      assignmentService.removePendingReview(progressReviewRequest.getAssignmentId());
  //    }
  //  }
}
