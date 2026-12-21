/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;

public final class AssignmentProgressReviewFactory extends DomainModelFactory {

  private AssignmentProgressReviewFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull AssignmentProgressReview initializeProgressReview(
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress,
      @Nonnull Instant now) {
    return AssignmentProgressReview.of(
        AssignmentProgressReviewIdExt.of(randomId()), assignment, message, updatedProgress, now);
  }
}
