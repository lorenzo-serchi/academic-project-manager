/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.AssignmentProgressReviewRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequest",
    description =
        "Represents a request for an assignment progress review in a space. Type (case-sensitive) is: "
            + AssignmentProgressReviewRequestDto.TYPE)
public final class AssignmentProgressReviewRequestDto extends RequestDto {

  public static final String TYPE = "assignment_progress_review";

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  private final @NotNull String assignmentId;

  @Schema(description = "The review performed for this request.", readOnly = true)
  private final AssignmentProgressReviewRequestReviewDto review;

  private <B extends Builder<B>> AssignmentProgressReviewRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = builder.assignmentId;
    this.review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String getAssignmentId() {
    return assignmentId;
  }

  public @Nullable AssignmentProgressReviewRequestReviewDto getReview() {
    return review;
  }

  @JsonProperty(DISCRIMINATOR_KEY)
  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String assignmentId;
    private AssignmentProgressReviewRequestReviewDto review;

    public B assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    public B review(@Nullable AssignmentProgressReviewRequestReviewDto review) {
      this.review = review;
      return self();
    }

    @Override
    public @Nonnull AssignmentProgressReviewRequestDto build() {
      return new AssignmentProgressReviewRequestDto(this);
    }
  }
}
