/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;

public final class SpaceEventFactory extends DomainEventFactory {

  private SpaceEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull SpaceCreated spaceCreated(
      @Nonnull Space space, @Nonnull Instant timestamp) {
    return new SpaceCreated(randomId(), timestamp, space.getSpaceId(), space.getName());
  }
}
