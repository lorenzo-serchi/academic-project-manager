/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.request.out.review.TaskAssignmentRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskAssignmentRequest",
    description =
        "Represents a task assignment request in a space. Type (case-sensitive) is: "
            + TaskAssignmentRequestDto.TYPE)
@JsonDeserialize(builder = TaskAssignmentRequestDto.Builder.class)
public final class TaskAssignmentRequestDto extends RequestDto {

  public static final String TYPE = "task_assignment";

  @Schema(description = "Identifier of the team that will be assigned.", readOnly = true)
  private final @NotNull String teamId;

  @Schema(description = "Identifier of the task that will be assigned.", readOnly = true)
  private final @NotNull String taskId;

  @Schema(description = "The review performed for this request.", readOnly = true)
  private final TaskAssignmentRequestReviewDto review;

  private <B extends Builder<B>> TaskAssignmentRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.taskId = builder.taskId;
    review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String getTeamId() {
    return teamId;
  }

  public @Nonnull String getTaskId() {
    return taskId;
  }

  public @Nullable TaskAssignmentRequestReviewDto getReview() {
    return review;
  }

  @JsonProperty(DISCRIMINATOR_KEY)
  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private String taskId;
    private TaskAssignmentRequestReviewDto review;

    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    public B taskId(@Nonnull String taskId) {
      this.taskId = taskId;
      return self();
    }

    public B review(@Nullable TaskAssignmentRequestReviewDto review) {
      this.review = review;
      return self();
    }

    @Override
    public @Nonnull TaskAssignmentRequestDto build() {
      return new TaskAssignmentRequestDto(this);
    }
  }
}
