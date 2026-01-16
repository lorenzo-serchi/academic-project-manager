/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TeamVerified extends TeamEvent {

  private final UserId teamLeaderUserId;

  TeamVerified(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamId aggregateId,
      @Nonnull UserId teamLeaderUserId) {
    super(id, timestamp, aggregateId);
    this.teamLeaderUserId = teamLeaderUserId;
  }

  public @Nonnull UserId teamLeaderUserId() {
    return teamLeaderUserId;
  }
}
