/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskAssignmentRequestReview",
    description = "Represents the review made for a task assignment request.")
public final class TaskAssignmentRequestReviewDto extends RequestReviewDto
    implements ApplicationDto {

  @Schema(description = "Details about the review performed.", readOnly = true)
  private final @NotNull ReviewDetailsDto details;

  private <B extends Builder<B>> TaskAssignmentRequestReviewDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.details = new ReviewDetailsDto(builder.assignmentId);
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
    if (!(o instanceof TaskAssignmentRequestReviewDto that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(details, that.details);
  }

  @Schema(name = "TaskAssignmentRequestReviewDetails")
  public record ReviewDetailsDto(
      @Schema(
              description =
                  "Identifier of the assignment created with the approval of this request.",
              readOnly = true)
          @NotNull
          String assignmentId)
      implements ApplicationDto {}

  public static class Builder<B extends Builder<B>> extends RequestReviewDto.Builder<B> {

    private String assignmentId;

    public B assignmentId(@Nullable String assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull TaskAssignmentRequestReviewDto build() {
      return new TaskAssignmentRequestReviewDto(this);
    }
  }
}
