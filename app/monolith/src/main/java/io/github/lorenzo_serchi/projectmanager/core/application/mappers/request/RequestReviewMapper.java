/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.RequestReviewDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.UserMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;

@ApplicationScoped
public class RequestReviewMapper {

  private final UserMapper userMapper;

  @Inject
  public RequestReviewMapper(@Nonnull UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  <B extends Builder<B>> @Nonnull B mapCommonFieldsOfReview(
      @Nonnull B reviewDtoBuilder, @Nonnull Request request) {
    return reviewDtoBuilder
        .reasonOfDenial(
            request.getReasonOfDenial() != null ? request.getReasonOfDenial().getText() : null)
        .reviewer(
            userMapper.toSummaryAppDto(Objects.requireNonNull(request.getReviewer()).getUser()))
        .reviewedAt(Objects.requireNonNull(request.getReviewedAt()));
  }

  <B extends Builder<B>> @Nonnull B mapCommonFieldsOfReview(
      @Nonnull B reviewDtoBuilder, @Nonnull RequestEntityDto entityDto) {
    return reviewDtoBuilder
        .reasonOfDenial(
            entityDto.reasonOfDenial() != null ? entityDto.reasonOfDenial().getText() : null)
        .reviewer(userMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.reviewer())))
        .reviewedAt(Objects.requireNonNull(entityDto.reviewedAt()));
  }
}
