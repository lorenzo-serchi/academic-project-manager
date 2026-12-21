/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamVerificationRequestReview",
    description = "Represents the review made for a team verification request.")
public final class TeamVerificationRequestReviewDto extends RequestReviewDto {

  private <B extends Builder<B>> TeamVerificationRequestReviewDto(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public static class Builder<B extends Builder<B>> extends RequestReviewDto.Builder<B> {

    @Override
    public @Nonnull TeamVerificationRequestReviewDto build() {
      return new TeamVerificationRequestReviewDto(this);
    }
  }
}
