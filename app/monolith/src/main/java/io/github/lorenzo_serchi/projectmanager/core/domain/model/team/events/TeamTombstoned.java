/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamStatus;

public final class TeamTombstoned extends TeamEvent {

  private final TeamStatus status;

  TeamTombstoned(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamIdExt aggregateId,
      @Nonnull TeamStatus status) {
    super(id, timestamp, aggregateId);
    this.status = Objects.requireNonNull(status);
  }

  public @Nonnull TeamStatus status() {
    return status;
  }
}
