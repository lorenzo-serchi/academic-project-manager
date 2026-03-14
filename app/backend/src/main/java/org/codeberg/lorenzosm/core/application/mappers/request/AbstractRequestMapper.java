/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.RequestReviewDto;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public abstract sealed class AbstractRequestMapper<T extends RequestEntityDto>
    extends AbstractMapperImpl<T, RequestDto>
    permits AssignmentProgressReviewRequestMapper,
        TaskAssignmentRequestMapper,
        TeamJoinRequestMapper,
        TeamVerificationRequestMapper {

  private final UserMapper userMapper;
  private final RequestStatusMapper requestStatusMapper;

  protected AbstractRequestMapper(
      @Nonnull CursorMapper<?, ?> cursorMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper) {
    super(cursorMapper);
    this.userMapper = userMapper;
    this.requestStatusMapper = requestStatusMapper;
  }

  protected final <B extends RequestReviewDto.Builder<B>> B toAppDto(
      @Nonnull RequestReviewDto.Builder<B> reviewDto,
      @Nonnull Request request,
      @Nullable User reviewerUser) {
    if (request.getReasonOfDenial() != null) {
      reviewDto.reasonOfDenial(
          request.getReasonOfDenial() != null ? request.getReasonOfDenial().getText() : null);
    }
    return reviewDto
        .reviewer(userMapper.toSummaryAppDto(reviewerUser))
        .reviewedAt(request.getReviewedAt());
  }

  protected final <B extends RequestDto.Builder<B>> B toAppDto(
      @Nonnull RequestDto.Builder<B> requestDto,
      @Nonnull Request request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser) {
    return requestDto
        .id(request.getRequestId().asString())
        .spaceId(spaceId.asString())
        .status(requestStatusMapper.toAppDto(request.getStatus()))
        .message(request.getMessage().getText())
        .requester(userMapper.toSummaryAppDto(requesterUser))
        .createdAt(request.getCreatedAt());
  }

  protected final <B extends RequestReviewDto.Builder<B>> B toSummaryAppDto(
      @Nonnull RequestReviewDto.Builder<B> reviewDto, @Nonnull RequestEntityDto requestEntityDto) {
    return reviewDto
        .reasonOfDenial(
            requestEntityDto.reasonOfDenial() != null
                ? requestEntityDto.reasonOfDenial().getText()
                : null)
        .reviewer(
            requestEntityDto.reviewer() != null
                ? userMapper.toListableAppDto(requestEntityDto.reviewer())
                : null)
        .reviewedAt(requestEntityDto.reviewedAt());
  }

  protected final <B extends RequestDto.Builder<B>> B toSummaryAppDto(
      @Nonnull RequestDto.Builder<B> requestDto, @Nonnull RequestEntityDto requestEntityDto) {
    return requestDto
        .id(requestEntityDto.requestId().asString())
        .spaceId(requestEntityDto.spaceId().asString())
        .status(requestStatusMapper.toAppDto(requestEntityDto.status()))
        .message(requestEntityDto.message().getText())
        .requester(userMapper.toListableAppDto(requestEntityDto.requester()))
        .createdAt(requestEntityDto.createdAt());
  }
}
