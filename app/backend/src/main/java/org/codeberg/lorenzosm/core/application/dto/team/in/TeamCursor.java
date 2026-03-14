/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.team.Team;

public final class TeamCursor extends BaseCursor<Team> {

  private Instant lastActiveAt;
  private Instant createdAt;

  public TeamCursor() {}

  public TeamCursor(long id, @Nullable Instant lastActiveAt, @Nullable Instant createdAt) {
    super(id);
    this.lastActiveAt = lastActiveAt;
    this.createdAt = createdAt;
  }

  public @Nullable Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
