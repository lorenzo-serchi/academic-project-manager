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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TaskAssignmentRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskAssignmentRequest",
    description =
        "Represents a task assignment request in a space. Type (case-sensitive) is: "
            + RequestTypeDto.TASK_ASSIGNMENT_KEY)
@JsonDeserialize(builder = TaskAssignmentRequestDto.Builder.class)
public final class TaskAssignmentRequestDto extends RequestDto {

  public static final RequestTypeDto TYPE = RequestTypeDto.TASK_ASSIGNMENT;
  public static final String TEAM_ID_KEY = "teamId";
  public static final String TASK_ID_KEY = "taskId";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String REVIEW_KEY = "review";

  @Schema(description = "Identifier of the team that will be assigned.", readOnly = true)
  @JsonProperty(TEAM_ID_KEY)
  private final @NotNull String teamId;

  @Schema(description = "Identifier of the task that will be assigned.", readOnly = true)
  @JsonProperty(TASK_ID_KEY)
  private final @NotNull String taskId;

  @Schema(description = "Title of the task that will be assigned.", readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  private final @NotNull String taskTitle;

  @Schema(description = "The review performed for this request.", readOnly = true)
  @JsonProperty(REVIEW_KEY)
  private final TaskAssignmentRequestReviewDto review;

  private <B extends Builder<B>> TaskAssignmentRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = builder.teamId;
    this.taskId = builder.taskId;
    this.taskTitle = builder.taskTitle;
    review = builder.review;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public @Nonnull String taskId() {
    return taskId;
  }

  public @Nonnull String taskTitle() {
    return taskTitle;
  }

  public @Nullable TaskAssignmentRequestReviewDto review() {
    return review;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamId, taskId, taskTitle, review);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskAssignmentRequestDto that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(teamId, that.teamId)
        && Objects.equals(taskId, that.taskId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(review, that.review);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String teamId;
    private String taskId;
    private String taskTitle;
    private TaskAssignmentRequestReviewDto review;

    public Builder() {
      super(RequestTypeDto.TASK_ASSIGNMENT);
    }

    @JsonProperty(TEAM_ID_KEY)
    public B teamId(@Nonnull String teamId) {
      this.teamId = teamId;
      return self();
    }

    @JsonProperty(TASK_ID_KEY)
    public B taskId(@Nonnull String taskId) {
      this.taskId = taskId;
      return self();
    }

    @JsonProperty(TASK_TITLE_KEY)
    public B taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return self();
    }

    @JsonProperty(REVIEW_KEY)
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
