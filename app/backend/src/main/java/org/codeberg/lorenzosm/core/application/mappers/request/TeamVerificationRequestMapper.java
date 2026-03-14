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
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamVerificationRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TeamVerificationRequestReviewDto;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamVerificationRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public final class TeamVerificationRequestMapper
    extends AbstractRequestMapper<TeamVerificationRequestEntityDto> {

  @Inject
  TeamVerificationRequestMapper(
      @Nonnull CursorMapper<Request, RequestCursor> cursorMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper) {
    super(cursorMapper, userMapper, requestStatusMapper);
  }

  public @Nonnull RequestDto toAppDto(
      @Nonnull TeamVerificationRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requester,
      @Nullable User reviewer) {
    TeamVerificationRequestReviewDto reviewDto = null;
    if (request.isReviewed()) {
      final var reviewDtoBuilder = TeamVerificationRequestReviewDto.newBuilder();
      reviewDto = super.toAppDto(reviewDtoBuilder, request, reviewer).build();
    }
    final var requestDto =
        TeamVerificationRequestDto.newBuilder()
            .teamId(request.getTeamId().asString())
            .review(reviewDto);
    return super.toAppDto(requestDto, request, spaceId, requester).build();
  }

  @Override
  public @Nonnull RequestDto toListableAppDto(@Nonnull TeamVerificationRequestEntityDto entityDto) {
    TeamVerificationRequestReviewDto reviewDto = null;
    if (entityDto.reviewedAt() != null) {
      final var reviewDtoBuilder = TeamVerificationRequestReviewDto.newBuilder();
      reviewDto = super.toSummaryAppDto(reviewDtoBuilder, entityDto).build();
    }
    final var requestDto = TeamVerificationRequestDto.newBuilder().review(reviewDto);
    if (entityDto.teamId() != null) {
      requestDto.teamId(entityDto.teamId().asString());
    }
    return super.toSummaryAppDto(requestDto, entityDto).build();
  }
}
