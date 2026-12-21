/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;

public final class AssignmentProgressReviewEventFactory extends DomainEventFactory {

  private AssignmentProgressReviewEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code assignmentProgressReview} is expected to be loaded
   * with its {@code assignment}.
   */
  public static @Nonnull AssignmentProgressReviewed assignmentProgressReviewed(
      @Nonnull AssignmentProgressReview assignmentProgressReview, @Nonnull Instant timestamp) {
    return new AssignmentProgressReviewed(
        randomId(),
        timestamp,
        assignmentProgressReview.getReviewId(),
        assignmentProgressReview.getAssignment().getAssignmentId(),
        assignmentProgressReview.getUpdatedProgress());
  }
}
