/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public final class TeamMemberTombstoned extends TeamMemberEvent {

  private final UserIdExt userId;

  public TeamMemberTombstoned(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamMemberIdExt aggregateId,
      @Nonnull UserIdExt userId) {
    super(id, timestamp, aggregateId);
    this.userId = userId;
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }
}
