/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;

public abstract sealed class AssignmentProgressReviewEvent
    extends AbstractDomainEvent<AssignmentProgressReviewIdExt> permits AssignmentProgressReviewed {

  AssignmentProgressReviewEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentProgressReviewIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
