/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;

public class AssignmentProgressReviewFactory extends DomainModelFactory {

  public static @Nonnull AssignmentProgressReview initializeProgressReview(
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress) {
    return AssignmentProgressReview.of(
        AssignmentProgressReviewId.of(randomId()), assignment, message, updatedProgress);
  }
}
