/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TaskAssignmentRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TaskAssignmentRequestReviewDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TaskAssignmentRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public final class TaskAssignmentRequestMapper
    extends AbstractRequestMapper<TaskAssignmentRequestEntityDto> {

  @Inject
  TaskAssignmentRequestMapper(
      @Nonnull CursorMapper<Task, TaskCursor> cursorMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper) {
    super(cursorMapper, userMapper, requestStatusMapper);
  }

  public @Nonnull RequestDto toAppDto(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requester,
      @Nullable User reviewer) {
    TaskAssignmentRequestReviewDto reviewDto = null;
    if (request.isReviewed()) {
      final var reviewDtoBuilder =
          TaskAssignmentRequestReviewDto.newBuilder()
              .assignmentId(request.getAssignmentId().asString());
      reviewDto = super.toAppDto(reviewDtoBuilder, request, reviewer).build();
    }
    final var requestDto =
        TaskAssignmentRequestDto.newBuilder()
            .teamId(request.getTeamId().asString())
            .taskId(request.getTaskId().asString())
            .review(reviewDto);
    return super.toAppDto(requestDto, request, spaceId, requester).build();
  }

  @Override
  public @Nonnull RequestDto toListableAppDto(@Nonnull TaskAssignmentRequestEntityDto entityDto) {
    TaskAssignmentRequestReviewDto reviewDto = null;
    if (entityDto.reviewedAt() != null) {
      final var reviewDtoBuilder =
          TaskAssignmentRequestReviewDto.newBuilder()
              .assignmentId(entityDto.assignmentId().asString());
      reviewDto = super.toSummaryAppDto(reviewDtoBuilder, entityDto).build();
    }
    final var requestDto = TaskAssignmentRequestDto.newBuilder().review(reviewDto);
    if (entityDto.teamId() != null) {
      requestDto.teamId(entityDto.teamId().asString());
    }
    if (entityDto.taskId() != null) {
      requestDto.taskId(entityDto.taskId().asString());
    }
    return super.toSummaryAppDto(requestDto, entityDto).build();
  }
}
