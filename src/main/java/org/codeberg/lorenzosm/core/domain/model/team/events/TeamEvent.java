/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public abstract sealed class TeamEvent extends AbstractDomainEvent<TeamId>
    permits TeamAssigned,
        TeamCreated,
        TeamDiscoverabilityChanged,
        TeamMemberCreated,
        TeamMemberDeleted,
        TeamVerified {

  TeamEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TeamId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
