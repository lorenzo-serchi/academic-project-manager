/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public abstract sealed class SpaceEvent extends AbstractDomainEvent<SpaceId>
    permits SpaceCreated {

  protected SpaceEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull SpaceId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
