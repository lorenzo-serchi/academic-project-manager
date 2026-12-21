/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.payloads;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewUpdatePayload",
    description = "Contains information about a new assignment progress review. Data may be stale.")
@JsonTypeName(AssignmentProgressReviewedUpdatePayloadDto.TYPE)
public final class AssignmentProgressReviewedUpdatePayloadDto implements UpdatePayloadDto {

  public static final String REVIEW_ID_KEY = "reviewId";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String ASSIGNMENT_ID_KEY = "assignmentId";
  public static final String PROGRESS_KEY = "progress";

  static final String TYPE = "assignment_progress_reviewed_payload";

  @Schema(description = "Identifier of the created assignment progress review.", readOnly = true)
  @JsonProperty(REVIEW_ID_KEY)
  private final @NotNull String reviewId;

  @Schema(
      description = "Title of the task of the assignment the review belongs to.",
      readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  private final @NotNull String taskTitle;

  @Schema(description = "Identifier of the assignment the review belongs to.", readOnly = true)
  @JsonProperty(ASSIGNMENT_ID_KEY)
  private final @NotNull String assignmentId;

  @Schema(description = "Progress set with the review.", readOnly = true)
  @JsonProperty(PROGRESS_KEY)
  private final @NotNull Byte progress;

  private AssignmentProgressReviewedUpdatePayloadDto(@Nonnull Builder builder) {
    reviewId = builder.reviewId;
    taskTitle = builder.taskTitle;
    assignmentId = builder.assignmentId;
    progress = builder.progress;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String reviewId() {
    return reviewId;
  }

  public @Nonnull String taskTitle() {
    return taskTitle;
  }

  public @Nonnull String assignmentId() {
    return assignmentId;
  }

  public byte progress() {
    return progress;
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewId, taskTitle, assignmentId, progress);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReviewedUpdatePayloadDto that)) return false;
    return Objects.equals(reviewId, that.reviewId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(progress, that.progress);
  }

  public static final class Builder {

    private String reviewId;
    private String taskTitle;
    private String assignmentId;
    private Byte progress;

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

    public Builder progress(@Nonnull Byte progress) {
      this.progress = progress;
      return this;
    }

    public @Nonnull AssignmentProgressReviewedUpdatePayloadDto build() {
      return new AssignmentProgressReviewedUpdatePayloadDto(this);
    }
  }
}
