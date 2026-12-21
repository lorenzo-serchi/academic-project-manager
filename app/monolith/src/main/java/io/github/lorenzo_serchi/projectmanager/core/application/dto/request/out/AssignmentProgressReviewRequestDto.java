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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.AssignmentProgressReviewRequestReviewDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequest",
    description =
        "Represents a request for an assignment progress review in a space. Type (case-sensitive) is: "
            + RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY)
@JsonDeserialize(builder = AssignmentProgressReviewRequestDto.Builder.class)
public final class AssignmentProgressReviewRequestDto extends RequestDto {

  public static final String ASSIGNMENT_ID_KEY = "assignmentId";
  public static final String TASK_TITLE_KEY = "taskTitle";
  public static final String REVIEW_KEY = "review";

  @Schema(description = "Identifier of the assignment.", readOnly = true)
  @JsonProperty(ASSIGNMENT_ID_KEY)
  private final @NotNull String assignmentId;

  @Schema(description = "Title of the task.", readOnly = true)
  @JsonProperty(TASK_TITLE_KEY)
  private final @NotNull String taskTitle;

  @Schema(description = "The review performed for this request.", readOnly = true)
  @JsonProperty(REVIEW_KEY)
  private final AssignmentProgressReviewRequestReviewDto review;

  private <B extends Builder<B>> AssignmentProgressReviewRequestDto(@Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = builder.assignmentId;
    this.taskTitle = builder.taskTitle;
    this.review = builder.review;
  }

  @SuppressWarnings("unchecked")
  public static <B extends Builder<B>> @Nonnull B newBuilder() {
    return (B) new Builder<>();
  }

  public @Nonnull String assignmentId() {
    return assignmentId;
  }

  public @Nullable AssignmentProgressReviewRequestReviewDto review() {
    return review;
  }

  public @Nonnull String taskTitle() {
    return taskTitle;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), assignmentId, taskTitle, review);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReviewRequestDto that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(assignmentId, that.assignmentId)
        && Objects.equals(taskTitle, that.taskTitle)
        && Objects.equals(review, that.review);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static class Builder<B extends Builder<B>> extends RequestDto.Builder<B> {

    private String assignmentId;
    private String taskTitle;
    private AssignmentProgressReviewRequestReviewDto review;

    public Builder() {
      super(RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW);
    }

    @JsonProperty(ASSIGNMENT_ID_KEY)
    public B assignmentId(@Nonnull String assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @JsonProperty(TASK_TITLE_KEY)
    public B taskTitle(@Nonnull String taskTitle) {
      this.taskTitle = taskTitle;
      return self();
    }

    @JsonProperty(REVIEW_KEY)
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
