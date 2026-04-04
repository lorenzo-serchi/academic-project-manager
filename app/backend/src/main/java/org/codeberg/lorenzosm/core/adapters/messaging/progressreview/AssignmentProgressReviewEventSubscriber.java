/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.progressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.UserIdUtils;
import org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event.AssignmentProgressReviewCreatedDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.AssignmentProgressReviewedUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.mappers.UpdatePayloadMapper;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;

public class AssignmentProgressReviewEventSubscriber {

  private final IdMapper idMapper;
  private final UserIdUtils userIdUtils;
  private final InboxService inboxService;
  private final UpdatePayloadMapper updatePayloadMapper;
  private final AssignmentService assignmentService;

  // FIXME: don't access repositories directly
  private final TaskRepository taskRepository;

  @Inject
  public AssignmentProgressReviewEventSubscriber(
      @Nonnull IdMapper idMapper,
      @Nonnull UserIdUtils userIdUtils,
      @Nonnull InboxService inboxService,
      @Nonnull UpdatePayloadMapper updatePayloadMapper,
      @Nonnull AssignmentService assignmentService,
      @Nonnull TaskRepository taskRepository) {
    this.idMapper = idMapper;
    this.inboxService = inboxService;
    this.userIdUtils = userIdUtils;
    this.updatePayloadMapper = updatePayloadMapper;
    this.assignmentService = assignmentService;
    this.taskRepository = taskRepository;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(Aggregates.ASSIGNMENT_PROGRESS_REVIEW)
        .withSubscriberId("AssignmentProgressReviewEventSubscriber ")
        .onEvent(AssignmentProgressReviewCreatedDto.class, this::dispatchToInbox)
        .onEvent(AssignmentProgressReviewCreatedDto.class, this::unmarkReviewPendingOnAssignment)
        .build();
  }

  void dispatchToInbox(@Nonnull AssignmentProgressReviewCreatedDto assignmentProgressReviewed) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            assignmentProgressReviewed.aggregateId(),
            AssignmentId::of,
            AssignmentNotFoundException::new);

    // FIXME [DRY] duplicated code with RequestEventSubscriber (for
    // AssignmentProgressReviewRequestedDto)
    // FIXME [performance] you only need the 'title', yet whole entity is fetched
    final String taskTitle =
        taskRepository
            .findByAssignment(assignmentId, NoLoadStrategy.instance())
            .orElseThrow(TaskNotFoundException::new)
            .getTitle()
            .getText();

    final String payload =
        updatePayloadMapper.toDomain(
            AssignmentProgressReviewedUpdatePayloadDto.newBuilder()
                .reviewId(assignmentProgressReviewed.aggregateId())
                .taskTitle(taskTitle)
                .assignmentId(assignmentId.asString())
                .progress(assignmentProgressReviewed.payload().progress())
                .build());

    final var createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(UpdateType.ASSIGNMENT_PROGRESS_REVIEWED)
            .payload(payload)
            .targetUserIds(userIdUtils.getForTeamMembers(assignmentId))
            .createdAt(assignmentProgressReviewed.timestamp())
            .build();

    inboxService.addUpdate(createUpdateCmd);
  }

  void unmarkReviewPendingOnAssignment(
      @Nonnull AssignmentProgressReviewCreatedDto progressReviewCreated) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            progressReviewCreated.payload().assignmentId(),
            AssignmentId::of,
            AssignmentNotFoundException::new);
    assignmentService.removePendingReview(assignmentId);
  }
}
