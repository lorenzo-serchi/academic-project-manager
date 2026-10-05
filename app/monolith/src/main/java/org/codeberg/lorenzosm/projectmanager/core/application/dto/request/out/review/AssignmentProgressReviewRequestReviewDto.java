/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequestReview",
    description = "Represents the review made for an assignment progress review request.")
public final class AssignmentProgressReviewRequestReviewDto extends RequestReviewDto
    implements ApplicationDto {

  @Schema(description = "Details about the review performed.", readOnly = true)
  private final @NotNull ReviewDetailsDto details;

  private <B extends Builder<B>> AssignmentProgressReviewRequestReviewDto(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.details =
        new ReviewDetailsDto(builder.assignmentProgressReviewId, builder.updatedProgress);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull ReviewDetailsDto details() {
    return details;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), details);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReviewRequestReviewDto that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(details, that.details);
  }

  @Schema(name = "AssignmentProgressReviewRequestReviewDetails")
  public record ReviewDetailsDto(
      @Schema(
              description =
                  "Identifier of the assignment progress review created with the approval of this request.",
              readOnly = true)
          @NotNull
          String assignmentProgressReviewId,
      @Schema(description = "Progress set with the review.", nullable = false, readOnly = true)
          byte updatedProgress)
      implements ApplicationDto {}

  public static class Builder<B extends Builder<B>> extends RequestReviewDto.Builder<B> {

    private String assignmentProgressReviewId;
    private byte updatedProgress;

    public B assignmentProgressReviewId(@Nonnull String assignmentProgressReviewId) {
      this.assignmentProgressReviewId = assignmentProgressReviewId;
      return self();
    }

    public B updatedProgress(byte updatedProgress) {
      this.updatedProgress = updatedProgress;
      return self();
    }

    @Override
    public @Nonnull AssignmentProgressReviewRequestReviewDto build() {
      return new AssignmentProgressReviewRequestReviewDto(this);
    }
  }
}
