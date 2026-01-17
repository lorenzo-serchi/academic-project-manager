/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

public abstract sealed class AssignmentEvent extends AbstractDomainEvent<AssignmentId>
    permits AdvisorAdded,
        AdvisorRemoved,
        AssignmentCreated,
        AssignmentEnded,
        AssignmentProgressChanged,
        AssignmentPublished {

  AssignmentEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull AssignmentId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
