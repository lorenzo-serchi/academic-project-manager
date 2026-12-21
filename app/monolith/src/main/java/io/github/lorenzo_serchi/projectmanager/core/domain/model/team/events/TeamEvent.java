/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public abstract sealed class TeamEvent extends AbstractDomainEvent<TeamIdExt>
    permits TeamCreated, TeamDiscoverabilityChanged, TeamTombstoned, TeamVerified {

  TeamEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TeamIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
