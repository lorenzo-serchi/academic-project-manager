/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TeamJoinRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamJoinRequest",
    description =
        "Represents a request to join a team. Type (case-sensitive) is: " + TeamJoinRequestDto.TYPE)
public final class TeamJoinRequestDto extends RequestDto {

  public static final String TYPE = "team_join";

  @Schema(description = "Identifier of the team that will be joined.", readOnly = true)
  private final @NotNull String teamId;

  @Schema(
      description = "The publishing consent in the team if the request is accepted.",
      readOnly = true)
  private final boolean publishingConsent;

  @Schema(description = "The review performed for this request.", readOnly = true)
  private final TeamJoinRequestReviewDto review;

  private <B extends Builder<B>> TeamJoinRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.publishingConsent = builder.publishingConsent;
    review = builder.review;
  }

  public static <B extends Builder<B>> TeamJoinRequestDto.Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String getTeamId() {
    return teamId;
  }

  public @Nullable TeamJoinRequestReviewDto getReview() {
    return review;
  }

  public boolean getPublishingConsent() {
    return publishingConsent;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private boolean publishingConsent;
    private TeamJoinRequestReviewDto review;

    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    public B publishingConsent(boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    public B review(@Nullable TeamJoinRequestReviewDto review) {
      this.review = review;
      return self();
    }

    @Override
    public @Nonnull TeamJoinRequestDto build() {
      return new TeamJoinRequestDto(this);
    }
  }
}
