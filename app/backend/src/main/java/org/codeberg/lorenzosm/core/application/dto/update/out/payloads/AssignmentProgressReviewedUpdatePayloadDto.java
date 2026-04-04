/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out.payloads;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.AssignmentProgressReviewedUpdatePayloadDto.Builder;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewUpdatePayload",
    description = "Contains information about a new assignment progress review. Data may be stale.")
@JsonTypeName(AssignmentProgressReviewedUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = Builder.class)
public final class AssignmentProgressReviewedUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "assignment_progress_reviewed_payload";
  private final String reviewId;
  private final String taskTitle;
  private final String assignmentId;
  private final byte progress;

  private AssignmentProgressReviewedUpdatePayloadDto(Builder builder) {
    reviewId = builder.reviewId;
    taskTitle = builder.taskTitle;
    assignmentId = builder.assignmentId;
    progress = builder.progress;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull String getReviewId() {
    return reviewId;
  }

  public @NotNull String getTaskTitle() {
    return taskTitle;
  }

  public @NotNull String getAssignmentId() {
    return assignmentId;
  }

  public @NotNull Byte getProgress() {
    return progress;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReviewedUpdatePayloadDto that)) return false;
    return progress == that.progress
        && Objects.equals(reviewId, that.reviewId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(assignmentId, that.assignmentId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewId, taskTitle, assignmentId, progress);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String reviewId;
    private String taskTitle;
    private String assignmentId;
    private byte progress;

    private Builder() {}

    public Builder reviewId(@Nonnull String reviewId) {
      this.reviewId = reviewId;
      return this;
    }

    public Builder taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return this;
    }

    public Builder assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder progress(byte progress) {
      this.progress = progress;
      return this;
    }

    public AssignmentProgressReviewedUpdatePayloadDto build() {
      return new AssignmentProgressReviewedUpdatePayloadDto(this);
    }
  }
}
