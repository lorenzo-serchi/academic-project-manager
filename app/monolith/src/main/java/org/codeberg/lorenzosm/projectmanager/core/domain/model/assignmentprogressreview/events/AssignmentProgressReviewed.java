/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;

public final class AssignmentProgressReviewed extends AssignmentProgressReviewEvent {

  private final AssignmentIdExt assignmentId;
  private final AssignmentProgress updatedProgress;

  AssignmentProgressReviewed(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentProgressReviewIdExt aggregateId,
      @Nonnull AssignmentIdExt assignmentId,
      @Nonnull AssignmentProgress updatedProgress) {
    super(id, timestamp, aggregateId);
    this.assignmentId = assignmentId;
    this.updatedProgress = updatedProgress;
  }

  public @Nonnull AssignmentIdExt getAssignmentId() {
    return assignmentId;
  }

  public @Nonnull AssignmentProgress getProgress() {
    return updatedProgress;
  }
}
