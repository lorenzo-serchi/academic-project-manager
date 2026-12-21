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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TeamJoinRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamJoinRequest",
    description =
        "Represents a request to join a team. Type (case-sensitive) is: "
            + RequestTypeDto.TEAM_JOIN_KEY)
@JsonDeserialize(builder = TeamJoinRequestDto.Builder.class)
public final class TeamJoinRequestDto extends RequestDto {

  public static final String TEAM_ID_KEY = "teamId";
  public static final String PUBLISHING_CONSENT_KEY = "publishingConsent";
  public static final String REVIEW_KEY = "review";

  @Schema(description = "Identifier of the team that will be joined.", readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  private final @NotNull String teamId;

  @Schema(
      description = "The publishing consent of the user in the team if the request is accepted.",
      readOnly = true)
  @JsonProperty(PUBLISHING_CONSENT_KEY)
  private final @NotNull Boolean publishingConsent;

  @Schema(description = "The review performed for this request.", readOnly = true)
  @JsonProperty(REVIEW_KEY)
  private final TeamJoinRequestReviewDto review;

  private <B extends Builder<B>> TeamJoinRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.publishingConsent = builder.publishingConsent;
    review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public @Nullable TeamJoinRequestReviewDto review() {
    return review;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamId, publishingConsent, review);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamJoinRequestDto that)) return false;
    if (!super.equals(o)) return false;
    return publishingConsent == that.publishingConsent
        && Objects.equals(teamId, that.teamId)
        && Objects.equals(review, that.review);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private Boolean publishingConsent;
    private TeamJoinRequestReviewDto review;

    public Builder() {
      super(RequestTypeDto.TEAM_JOIN);
    }

    @JsonProperty(TEAM_ID_KEY)
    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    @JsonProperty(PUBLISHING_CONSENT_KEY)
    public B publishingConsent(@Nonnull Boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    @JsonProperty(REVIEW_KEY)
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
