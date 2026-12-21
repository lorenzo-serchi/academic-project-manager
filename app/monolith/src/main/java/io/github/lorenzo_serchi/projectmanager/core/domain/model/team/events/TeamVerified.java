/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TeamVerified extends TeamEvent {

  private final UserIdExt teamLeaderUserId;

  public TeamVerified(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamIdExt aggregateId,
      @Nonnull UserIdExt teamLeaderUserId) {
    super(id, timestamp, aggregateId);
    this.teamLeaderUserId = teamLeaderUserId;
  }

  public @Nonnull UserIdExt teamLeaderUserId() {
    return teamLeaderUserId;
  }
}
