/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TaskAssignmentRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.TaskAssignmentRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TaskAssignmentRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TaskAssignmentRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
public non-sealed class TaskAssignmentRequestReqMapper
    extends AbstractRequestReqMapper<
        TaskAssignmentRequestCreationReq, TaskAssignmentRequestReviewReq> {

  @Inject
  TaskAssignmentRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull RequestCreationCmd toCommand(
      @Nonnull TaskAssignmentRequestCreationReq req, @Nonnull UserIdExt userId) {
    final TaskIdExt taskId;
    try {
      taskId = TaskIdExt.of(req.taskId());
    } catch (InvalidEntityIdException e) {
      throw TaskException.ofNotFound(req.taskId());
    }
    final TeamIdExt teamId;
    try {
      teamId = TeamIdExt.of(req.teamId());
    } catch (InvalidEntityIdException e) {
      throw TeamException.ofNotFound(req.teamId());
    }
    final var createRequestCmd =
        TaskAssignmentRequestCreationCmd.newBuilder()
            .taskId(taskId)
            .teamId(teamId)
            .requesterUserId(userId);
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull RequestReviewCmd toCommand(
      @Nonnull TaskAssignmentRequestReviewReq req,
      @Nonnull String requestId,
      @Nonnull UserIdExt userId) {
    final Set<UserIdExt> advisorUserIds =
        idMapper.toDomainSkippingInvalid(req.getAdvisorUserIds(), UserIdExt::of);

    final var reviewRequestCmd =
        TaskAssignmentRequestReviewCmd.newBuilder().advisorUserIds(advisorUserIds);
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
