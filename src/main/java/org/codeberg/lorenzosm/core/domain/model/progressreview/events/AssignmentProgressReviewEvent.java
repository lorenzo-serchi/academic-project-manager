/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewId;

public abstract sealed class AssignmentProgressReviewEvent
    extends AbstractDomainEvent<AssignmentProgressReviewId>
    permits AssignmentProgressReviewed {

  AssignmentProgressReviewEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentProgressReviewId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
