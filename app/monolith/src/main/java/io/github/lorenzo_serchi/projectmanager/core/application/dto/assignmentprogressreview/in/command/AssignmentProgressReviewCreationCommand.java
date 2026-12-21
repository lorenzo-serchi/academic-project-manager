/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

public class AssignmentProgressReviewCreationCommand {

  private final AssignmentIdExt assignmentId;
  private final ProgressReviewMessage message;
  private final AssignmentProgress updatedProgress;

  private AssignmentProgressReviewCreationCommand(@Nonnull Builder builder) {
    assignmentId = Objects.requireNonNull(builder.assignmentId);
    message = Objects.requireNonNull(builder.message);
    updatedProgress = Objects.requireNonNull(builder.updatedProgress);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull ProgressReviewMessage message() {
    return message;
  }

  public @Nonnull AssignmentProgress updatedProgress() {
    return updatedProgress;
  }

  public static final class Builder {

    private AssignmentIdExt assignmentId;
    private ProgressReviewMessage message;
    private AssignmentProgress updatedProgress;

    private Builder() {}

    public Builder assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder message(@Nonnull ProgressReviewMessage message) {
      this.message = message;
      return this;
    }

    public Builder updatedProgress(@Nonnull AssignmentProgress updatedProgress) {
      this.updatedProgress = updatedProgress;
      return this;
    }

    public @Nonnull AssignmentProgressReviewCreationCommand build() {
      return new AssignmentProgressReviewCreationCommand(this);
    }
  }
}
