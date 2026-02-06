/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateTaskAssignmentRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewTaskAssignmentRequestReq;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
public non-sealed class TaskAssignmentRequestReqMapper
    extends
    AbstractRequestReqMapper<CreateTaskAssignmentRequestReq, ReviewTaskAssignmentRequestReq> {

  @Inject
  TaskAssignmentRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull CreateRequestCmd toCommand(
      @Nonnull CreateTaskAssignmentRequestReq req, @Nonnull UserId userId) {
    final TaskId taskId;
    try {
      taskId = TaskId.of(req.taskId());
    } catch (InvalidEntityIdException e) {
      throw new TaskNotFoundException(req.taskId());
    }
    final TeamId teamId;
    try {
      teamId = TeamId.of(req.teamId());
    } catch (InvalidEntityIdException e) {
      throw new TeamNotFoundException(req.teamId());
    }
    final var createRequestCmd =
        CreateTaskAssignmentRequestCmd.newBuilder()
            .taskId(taskId)
            .teamId(teamId)
            .requesterUserId(userId);
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull ReviewRequestCmd toCommand(
      @Nonnull ReviewTaskAssignmentRequestReq req,
      @Nonnull String requestId,
      @Nonnull UserId userId) {
    final Set<UserId> advisorUserIds =
        idMapper.toDomainSkippingInvalid(req.getAdvisorUserIds(), UserId::of);

    final var reviewRequestCmd =
        ReviewTaskAssignmentRequestCmd.newBuilder().advisorUserIds(advisorUserIds);
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
