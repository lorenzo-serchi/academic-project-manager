/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public final class SpaceCreated extends SpaceEvent {

  private final SpaceName spaceName;

  SpaceCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull SpaceIdExt aggregateId,
      @Nonnull SpaceName spaceName) {
    super(id, timestamp, aggregateId);
    this.spaceName = spaceName;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }
}
