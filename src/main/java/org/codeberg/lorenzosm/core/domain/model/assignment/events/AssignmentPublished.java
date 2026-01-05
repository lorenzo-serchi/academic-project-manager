/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

public final class AssignmentPublished extends AssignmentEvent {

  AssignmentPublished(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull AssignmentId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
