/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.TeamVerificationRequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TeamVerificationRequestReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TeamVerificationRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;

@ApplicationScoped
public final class TeamVerificationRequestMapper {

  private final RequestReviewMapper requestReviewMapper;

  @Inject
  public TeamVerificationRequestMapper(@Nonnull RequestReviewMapper requestReviewMapper) {
    this.requestReviewMapper = requestReviewMapper;
  }

  /**
   * <strong>Performance notes</strong>: {@code request} is expected to be loaded with its {@code
   * team}.
   */
  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TeamVerificationRequest request) {
    return (B)
        TeamVerificationRequestDto.newBuilder()
            .teamId(request.getTeam().getTeamId().toString())
            .review(
                request.isReviewed()
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TeamVerificationRequestReviewDto.newBuilder().self(), request)
                        .build()
                    : null);
  }

  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TeamVerificationRequestEntityDto entityDto) {
    return (B)
        TeamVerificationRequestDto.newBuilder()
            .teamId(entityDto.teamId().toString())
            .review(
                entityDto.reviewedAt() != null
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TeamVerificationRequestReviewDto.newBuilder().self(), entityDto)
                        .build()
                    : null);
  }
}
