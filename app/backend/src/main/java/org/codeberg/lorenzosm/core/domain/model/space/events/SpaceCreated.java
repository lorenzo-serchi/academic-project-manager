/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public final class SpaceCreated extends SpaceEvent {

  private final SpaceName spaceName;

  SpaceCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull SpaceId aggregateId,
      @Nonnull SpaceName spaceName) {
    super(id, timestamp, aggregateId);
    this.spaceName = spaceName;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }
}
