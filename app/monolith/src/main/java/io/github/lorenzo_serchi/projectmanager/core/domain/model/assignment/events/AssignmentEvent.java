/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;

public abstract sealed class AssignmentEvent extends AbstractDomainEvent<AssignmentIdExt>
    permits AdvisorAdded,
        AdvisorRemoved,
        AssignmentCreated,
        AssignmentEnded,
        AssignmentProgressChanged,
        AssignmentPublishedStatusChanged,
        AssignmentScoreChanged,
        AssignmentTombstoned {

  AssignmentEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull AssignmentIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
