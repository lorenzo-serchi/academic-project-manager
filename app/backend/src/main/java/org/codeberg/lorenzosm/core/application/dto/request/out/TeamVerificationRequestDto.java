/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TeamVerificationRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamVerificationRequest",
    description =
        "Represents a request made by a team leader to verify their team. Type (case-sensitive) is: "
            + TeamJoinRequestDto.TYPE)
public final class TeamVerificationRequestDto extends RequestDto {

  public static final String TYPE = "team_verification";

  @Schema(description = "Identifier of the team that will be verified.", readOnly = true)
  private final @NotNull String teamId;

  @Schema(description = "The review performed for this request.", readOnly = true)
  private final TeamVerificationRequestReviewDto review;

  private <B extends Builder<B>> TeamVerificationRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String getTeamId() {
    return teamId;
  }

  public @Nonnull String getType() {
    return TYPE;
  }

  public @Nullable TeamVerificationRequestReviewDto getReview() {
    return review;
  }

  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private TeamVerificationRequestReviewDto review;

    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    public B review(@Nullable TeamVerificationRequestReviewDto review) {
      this.review = review;
      return self();
    }

    @Override
    public @Nonnull TeamVerificationRequestDto build() {
      return new TeamVerificationRequestDto(this);
    }
  }
}
