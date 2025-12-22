/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TeamMemberDeleted extends TeamEvent {

  private final UserId userId;

  public TeamMemberDeleted(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamId aggregateId,
      @Nonnull UserId userId) {
    super(id, timestamp, aggregateId);
    this.userId = userId;
  }

  public @Nonnull UserId userId() {
    return userId;
  }
}
