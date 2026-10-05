/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public final class AdvisorRemoved extends AssignmentEvent {

  private final UserIdExt advisorUserId;

  AdvisorRemoved(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      @Nonnull UserIdExt advisorUserId) {
    super(id, timestamp, aggregateId);
    this.advisorUserId = advisorUserId;
  }

  public @Nonnull UserIdExt advisorUserId() {
    return advisorUserId;
  }
}
