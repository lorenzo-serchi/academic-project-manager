/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamJoinRequestReview",
    description = "Represents the review made for a request to join a team.")
public final class TeamJoinRequestReviewDto extends RequestReviewDto implements ApplicationDto {

  <B extends Builder<B>> TeamJoinRequestReviewDto(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public static class Builder<B extends Builder<B>> extends RequestReviewDto.Builder<B> {

    @Override
    public @Nonnull TeamJoinRequestReviewDto build() {
      return new TeamJoinRequestReviewDto(this);
    }
  }
}
