/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.progressreview;

public class AssignmentProgressReviewEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final IdMapper idMapper;
  //  private final UserIdUtils userIdUtils;
  //  private final InboxService inboxService;
  //  private final UpdatePayloadMapper updatePayloadMapper;
  //  private final AssignmentService assignmentService;
  //  private final TaskRepository taskRepository;
  //
  //  @Inject
  //  public AssignmentProgressReviewEventSubscriber(
  //      @Nonnull IdMapper idMapper,
  //      @Nonnull UserIdUtils userIdUtils,
  //      @Nonnull InboxService inboxService,
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper,
  //      @Nonnull AssignmentService assignmentService,
  //      @Nonnull TaskRepository taskRepository) {
  //    this.idMapper = idMapper;
  //    this.inboxService = inboxService;
  //    this.userIdUtils = userIdUtils;
  //    this.updatePayloadMapper = updatePayloadMapper;
  //    this.assignmentService = assignmentService;
  //    this.taskRepository = taskRepository;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(Aggregates.ASSIGNMENT_PROGRESS_REVIEW)
  //        .withSubscriberId("AssignmentProgressReviewEventSubscriber ")
  //        .onEvent(AssignmentProgressReviewCreatedDto.class, this::dispatchToInbox)
  //        .onEvent(AssignmentProgressReviewCreatedDto.class,
  // this::unmarkReviewPendingOnAssignment)
  //        .build();
  //  }
  //
  //  void dispatchToInbox(@Nonnull AssignmentProgressReviewCreatedDto assignmentProgressReviewed) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final AssignmentId assignmentId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentProgressReviewed.aggregateId(),
  //            AssignmentId::of,
  //            AssignmentException::ofNotFound);
  //
  //    // FIXME [maintainability] [dry] duplicated code with RequestEventSubscriber (for
  //    // AssignmentProgressReviewRequestedDto)
  //    // FIXME [performance] you only need the 'title', yet whole entity is fetched
  //    final String taskTitle =
  //        taskRepository
  //            .loadByAssignment(
  //                assignmentId, NoLoadStrategy.instance(), Tombstoned.EXCLUDE, LockType.NONE)
  //            .orElseThrow(TaskException::ofNotFound)
  //            .getTitle()
  //            .getText();
  //
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            AssignmentProgressReviewedUpdatePayloadDto.newBuilder()
  //                .reviewId(assignmentProgressReviewed.aggregateId())
  //                .taskTitle(taskTitle)
  //                .assignmentId(assignmentId.toString())
  //                .progress(assignmentProgressReviewed.payload().progress())
  //                .build());
  //
  //    final var createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(UpdateType.ASSIGNMENT_PROGRESS_REVIEWED)
  //            .payload(payload)
  //            .targetUserIds(userIdUtils.getForTeamMembers(assignmentId))
  //            .createdAt(assignmentProgressReviewed.timestamp())
  //            .build();
  //
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
  //
  //  void unmarkReviewPendingOnAssignment(
  //      @Nonnull AssignmentProgressReviewCreatedDto progressReviewCreated) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final AssignmentId assignmentId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            progressReviewCreated.payload().assignmentId(),
  //            AssignmentId::of,
  //            AssignmentException::ofNotFound);
  //    assignmentService.removePendingReview(assignmentId);
  //  }
}
