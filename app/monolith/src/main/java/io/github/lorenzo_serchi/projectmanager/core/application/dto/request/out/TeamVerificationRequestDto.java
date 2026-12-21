/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TeamVerificationRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamVerificationRequest",
    description =
        "Represents a request made by a team leader to verify their team. Type (case-sensitive) is: "
            + RequestTypeDto.TEAM_VERIFICATION_KEY)
@JsonDeserialize(builder = TeamVerificationRequestDto.Builder.class)
public final class TeamVerificationRequestDto extends RequestDto {

  private static final String TEAM_ID_KEY = "teamId";
  private static final String REVIEW_KEY = "review";

  @Schema(description = "Identifier of the team that will be verified.", readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  private final @NotNull String teamId;

  @Schema(description = "The review performed for this request.", readOnly = true)
  @JsonProperty(REVIEW_KEY)
  private final TeamVerificationRequestReviewDto review;

  private <B extends Builder<B>> TeamVerificationRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public @Nullable TeamVerificationRequestReviewDto review() {
    return review;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamId, review);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamVerificationRequestDto that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(teamId, that.teamId) && Objects.equals(review, that.review);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private TeamVerificationRequestReviewDto review;

    public Builder() {
      super(RequestTypeDto.TEAM_VERIFICATION);
    }

    @JsonProperty(TEAM_ID_KEY)
    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    @JsonProperty(REVIEW_KEY)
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
