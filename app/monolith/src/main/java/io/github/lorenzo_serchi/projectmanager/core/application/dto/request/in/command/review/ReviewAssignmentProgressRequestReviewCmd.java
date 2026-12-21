/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

public final class ReviewAssignmentProgressRequestReviewCmd extends RequestReviewCmd {

  private final ProgressReviewMessage progressReviewMessage;
  private final AssignmentProgress updatedProgress;

  private <B extends Builder<B>> ReviewAssignmentProgressRequestReviewCmd(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.progressReviewMessage = Objects.requireNonNull(builder.progressReviewMessage);
    this.updatedProgress = Objects.requireNonNull(builder.updatedProgress);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull ProgressReviewMessage getProgressReviewMessage() {
    return progressReviewMessage;
  }

  public @Nonnull AssignmentProgress getUpdatedProgress() {
    return updatedProgress;
  }

  public static class Builder<B extends Builder<B>> extends RequestReviewCmd.Builder<B> {

    private ProgressReviewMessage progressReviewMessage;
    private AssignmentProgress updatedProgress;

    public B progressReviewMessage(@Nonnull ProgressReviewMessage progressReviewMessage) {
      this.progressReviewMessage = progressReviewMessage;
      return self();
    }

    public B updatedProgress(@Nonnull AssignmentProgress updatedProgress) {
      this.updatedProgress = updatedProgress;
      return self();
    }

    public @Nonnull ReviewAssignmentProgressRequestReviewCmd build() {
      return new ReviewAssignmentProgressRequestReviewCmd(this);
    }
  }
}
