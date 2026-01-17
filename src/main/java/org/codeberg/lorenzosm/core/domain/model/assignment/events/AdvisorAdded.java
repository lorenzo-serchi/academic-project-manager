/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class AdvisorAdded extends AssignmentEvent {

  private final UserId advisorUserId;

  AdvisorAdded(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentId aggregateId,
      @Nonnull UserId advisorUserId) {
    super(id, timestamp, aggregateId);
    this.advisorUserId = advisorUserId;
  }

  public @Nonnull UserId advisorUserId() {
    return advisorUserId;
  }
}
