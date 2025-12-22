/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TeamDiscoverabilityChanged extends TeamEvent {

  private final boolean discoverable;

  public TeamDiscoverabilityChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamId aggregateId,
      boolean discoverable) {
    super(id, timestamp, aggregateId);
    this.discoverable = discoverable;
  }

  public boolean isDiscoverable() {
    return discoverable;
  }
}
