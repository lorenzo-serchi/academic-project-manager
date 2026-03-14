/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.AssignmentProgressReviewRequestReviewDto;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.AssignmentProgressReviewRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReview;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public final class AssignmentProgressReviewRequestMapper
    extends AbstractRequestMapper<AssignmentProgressReviewRequestEntityDto> {

  AssignmentProgressReviewRequestMapper(
      @Nonnull
          CursorMapper<AssignmentProgressReview, ? extends BaseCursor<AssignmentProgressReview>>
              cursorMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper) {
    super(cursorMapper, userMapper, requestStatusMapper);
  }

  public @Nonnull RequestDto toAppDto(
      @Nonnull AssignmentProgressReviewRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requester,
      @Nullable User reviewer) {
    AssignmentProgressReviewRequestReviewDto reviewDto = null;
    if (request.isReviewed()) {
      final var reviewDtoBuilder =
          AssignmentProgressReviewRequestReviewDto.newBuilder()
              .assignmentProgressReviewId(request.getAssignmentId().asString());
      reviewDto = super.toAppDto(reviewDtoBuilder, request, reviewer).build();
    }
    final var requestDto =
        AssignmentProgressReviewRequestDto.newBuilder()
            .assignmentId(request.getAssignmentId().asString())
            .review(reviewDto);
    return super.toAppDto(requestDto, request, spaceId, requester).build();
  }

  @Override
  public @Nonnull RequestDto toListableAppDto(
      @Nonnull AssignmentProgressReviewRequestEntityDto entityDto) {
    AssignmentProgressReviewRequestReviewDto reviewDto = null;
    if (entityDto.reviewedAt() != null) {
      final var reviewDtoBuilder =
          AssignmentProgressReviewRequestReviewDto.newBuilder()
              .assignmentProgressReviewId(entityDto.assignmentId().asString());
      reviewDto = super.toSummaryAppDto(reviewDtoBuilder, entityDto).build();
    }

    final var requestDto = AssignmentProgressReviewRequestDto.newBuilder().review(reviewDto);
    if (entityDto.assignmentId() != null) {
      requestDto.assignmentId(entityDto.assignmentId().asString());
    }
    return super.toSummaryAppDto(requestDto, entityDto).build();
  }
}
