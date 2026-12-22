/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.TeamJoinRequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TeamJoinRequestReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TeamJoinRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@ApplicationScoped
public final class TeamJoinRequestMapper {

  private final RequestReviewMapper requestReviewMapper;

  @Inject
  public TeamJoinRequestMapper(@Nonnull RequestReviewMapper requestReviewMapper) {
    this.requestReviewMapper = requestReviewMapper;
  }

  /**
   * <strong>Performance notes</strong>: {@code request} is expected to be loaded with its {@code
   * team}.
   */
  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TeamJoinRequest request) {
    return (B)
        TeamJoinRequestDto.newBuilder()
            .teamId(request.getTeam().getTeamId().toString())
            .publishingConsent(request.getPublishingConsent())
            .review(
                request.isReviewed()
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TeamJoinRequestReviewDto.newBuilder().self(), request)
                        .build()
                    : null);
  }

  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TeamJoinRequestEntityDto entityDto) {
    return (B)
        TeamJoinRequestDto.newBuilder()
            .teamId(entityDto.teamId().toString())
            .publishingConsent(entityDto.publishingConsent())
            .review(
                entityDto.reviewedAt() != null
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TeamJoinRequestReviewDto.newBuilder().self(), entityDto)
                        .build()
                    : null);
  }
}
