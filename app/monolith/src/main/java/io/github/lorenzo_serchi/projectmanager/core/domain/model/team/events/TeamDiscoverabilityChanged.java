/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamDiscoverabilityChanged extends TeamEvent {

  private final boolean discoverable;

  public TeamDiscoverabilityChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamIdExt aggregateId,
      boolean discoverable) {
    super(id, timestamp, aggregateId);
    this.discoverable = discoverable;
  }

  public boolean getDiscoverable() {
    return discoverable;
  }
}
