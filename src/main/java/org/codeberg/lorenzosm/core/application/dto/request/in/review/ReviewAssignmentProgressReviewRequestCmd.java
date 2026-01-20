/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.review;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage;

public final class ReviewAssignmentProgressReviewRequestCmd extends ReviewRequestCmd {

  private final ProgressReviewMessage progressReviewMessage;
  private final AssignmentProgress updatedProgress;

  private <B extends Builder<B>> ReviewAssignmentProgressReviewRequestCmd(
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

  public static class Builder<B extends Builder<B>> extends ReviewRequestCmd.Builder<B> {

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

    public @Nonnull ReviewAssignmentProgressReviewRequestCmd build() {
      return new ReviewAssignmentProgressReviewRequestCmd(this);
    }
  }
}
