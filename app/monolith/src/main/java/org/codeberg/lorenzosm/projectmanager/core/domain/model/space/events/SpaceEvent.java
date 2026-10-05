/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.space.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;

public abstract sealed class SpaceEvent extends AbstractDomainEvent<SpaceIdExt>
    permits SpaceCreated {

  SpaceEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull SpaceIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
