/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;

public final class AssignmentProgressReviewRequestEntityDto extends RequestEntityDto {

  private final AssignmentIdExt assignmentId;
  private final TaskTitle taskTitle;
  private final AssignmentProgressReviewIdExt assignmentProgressReviewId;
  private final AssignmentProgress updatedProgress;

  public <B extends Builder<B>> AssignmentProgressReviewRequestEntityDto(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = Objects.requireNonNull(builder.assignmentId);
    this.taskTitle = Objects.requireNonNull(builder.taskTitle);
    this.assignmentProgressReviewId = builder.assignmentProgressReviewId;
    this.updatedProgress = builder.updatedProgress;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull TaskTitle taskTitle() {
    return taskTitle;
  }

  public @Nullable AssignmentProgressReviewIdExt assignmentProgressReviewId() {
    return assignmentProgressReviewId;
  }

  public @Nullable AssignmentProgress updatedProgress() {
    return updatedProgress;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private AssignmentIdExt assignmentId;
    private TaskTitle taskTitle;
    private AssignmentProgressReviewIdExt assignmentProgressReviewId;
    private AssignmentProgress updatedProgress;

    public B assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    public B taskTitle(@Nonnull TaskTitle taskTitle) {
      this.taskTitle = taskTitle;
      return self();
    }

    public B assignmentProgressReviewId(
        @Nullable AssignmentProgressReviewIdExt assignmentProgressReviewId) {
      this.assignmentProgressReviewId = assignmentProgressReviewId;
      return self();
    }

    public B updatedProgress(@Nullable AssignmentProgress updatedProgress) {
      this.updatedProgress = updatedProgress;
      return self();
    }

    @Override
    public @Nonnull AssignmentProgressReviewRequestEntityDto build() {
      return new AssignmentProgressReviewRequestEntityDto(this);
    }
  }
}
