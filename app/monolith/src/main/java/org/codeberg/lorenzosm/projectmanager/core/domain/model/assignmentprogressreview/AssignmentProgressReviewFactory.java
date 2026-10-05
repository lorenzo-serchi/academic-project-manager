/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;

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
