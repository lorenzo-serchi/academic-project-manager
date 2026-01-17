/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewId;

public final class AssignmentProgressReviewed extends AssignmentProgressReviewEvent {

  private final AssignmentId assignmentId;
  private final AssignmentProgress updatedProgress;

  AssignmentProgressReviewed(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentProgressReviewId aggregateId,
      @Nonnull AssignmentId assignmentId,
      @Nonnull AssignmentProgress updatedProgress) {
    super(id, timestamp, aggregateId);
    this.assignmentId = assignmentId;
    this.updatedProgress = updatedProgress;
  }

  public @Nonnull AssignmentId getAssignmentId() {
    return assignmentId;
  }

  public @Nonnull AssignmentProgress getProgress() {
    return updatedProgress;
  }
}
