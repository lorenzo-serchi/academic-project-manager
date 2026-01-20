/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.update.out.AssignmentProgressReviewedUpdatePayloadDto.Builder;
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
  private final byte progress;

  private AssignmentProgressReviewedUpdatePayloadDto(Builder builder) {
    reviewId = builder.reviewId;
    taskTitle = builder.taskTitle;
    progress = builder.progress;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public String getReviewId() {
    return reviewId;
  }

  public String getTaskTitle() {
    return taskTitle;
  }

  public byte getProgress() {
    return progress;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public static final class Builder {

    private String reviewId;
    private String taskTitle;
    private byte progress;

    private Builder() {}

    public Builder reviewId(String reviewId) {
      this.reviewId = reviewId;
      return this;
    }

    public Builder taskTitle(String taskTitle) {
      this.taskTitle = taskTitle;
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
