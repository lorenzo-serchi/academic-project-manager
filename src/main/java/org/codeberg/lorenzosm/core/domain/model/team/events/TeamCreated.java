/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TeamCreated extends TeamEvent {

  private final SpaceId spaceId;

  TeamCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamId aggregateId,
      @Nonnull SpaceId spaceId) {
    super(id, timestamp, aggregateId);
    this.spaceId = spaceId;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }
}
