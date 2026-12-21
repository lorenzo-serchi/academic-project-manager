/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;

public abstract sealed class AssignmentProgressReviewEvent
    extends AbstractDomainEvent<AssignmentProgressReviewIdExt> permits AssignmentProgressReviewed {

  AssignmentProgressReviewEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentProgressReviewIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
