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
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamJoinRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TeamJoinRequestReviewDto;
import org.codeberg.lorenzosm.core.application.mappers.UserMapper;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamJoinRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public final class TeamJoinRequestMapper extends AbstractRequestMapper<TeamJoinRequestEntityDto> {

  @Inject
  TeamJoinRequestMapper(
      @Nonnull CursorMapper<Request, RequestCursor> cursorMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper) {
    super(cursorMapper, userMapper, requestStatusMapper);
  }

  public @Nonnull RequestDto toAppDto(
      @Nonnull TeamJoinRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requester,
      @Nullable User reviewer) {
    TeamJoinRequestReviewDto reviewDto = null;
    if (request.isReviewed()) {
      final var reviewDtoBuilder = TeamJoinRequestReviewDto.newBuilder();
      reviewDto = super.toAppDto(reviewDtoBuilder, request, reviewer).build();
    }
    final var requestDto =
        TeamJoinRequestDto.newBuilder()
            .teamId(request.getTeamId().asString())
            .publishingConsent(request.getPublishingConsent())
            .review(reviewDto);
    return super.toAppDto(requestDto, request, spaceId, requester).build();
  }

  @Override
  public @Nonnull RequestDto toListableAppDto(@Nonnull TeamJoinRequestEntityDto entityDto) {
    TeamJoinRequestReviewDto reviewDto = null;
    if (entityDto.reviewedAt() != null) {
      final var reviewDtoBuilder = TeamJoinRequestReviewDto.newBuilder();
      reviewDto = super.toSummaryAppDto(reviewDtoBuilder, entityDto).build();
    }
    final var requestDto = TeamJoinRequestDto.newBuilder().review(reviewDto);
    if (entityDto.teamId() != null) {
      requestDto.teamId(entityDto.teamId().asString());
    }
    if (entityDto.publishingConsent() != null) {
      requestDto.publishingConsent(entityDto.publishingConsent());
    }
    return super.toSummaryAppDto(requestDto, entityDto).build();
  }
}
