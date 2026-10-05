/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;

public abstract sealed class TeamEvent extends AbstractDomainEvent<TeamIdExt>
    permits TeamCreated, TeamDiscoverabilityChanged, TeamTombstoned, TeamVerified {

  TeamEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TeamIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
