/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewId;

public final class AssignmentProgressReviewEventFactory extends DomainEventFactory {

  public static @Nonnull AssignmentProgressReviewed assignmentProgressReviewed(
      @Nonnull AssignmentProgressReviewId reviewId,
      @Nonnull AssignmentId assignmentId,
      @Nonnull AssignmentProgress updatedProgress) {
    return new AssignmentProgressReviewed(
        randomId(), Instant.now(), reviewId, assignmentId, updatedProgress);
  }
}
