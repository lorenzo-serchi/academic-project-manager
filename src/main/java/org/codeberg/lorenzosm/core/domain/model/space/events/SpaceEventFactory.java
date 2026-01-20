/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public final class SpaceEventFactory extends DomainEventFactory {

  private SpaceEventFactory() {}

  public static @Nonnull SpaceCreated spaceCreated(
      @Nonnull SpaceId spaceId, @Nonnull SpaceName name) {
    return new SpaceCreated(randomId(), Instant.now(), spaceId, name);
  }
}
