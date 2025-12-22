/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TeamAssigned extends TeamEvent {

  private final TaskId taskId;

  public TeamAssigned(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamId aggregateId,
      @Nonnull TaskId taskId) {
    super(id, timestamp, aggregateId);
    this.taskId = taskId;
  }

  public @Nonnull TaskId taskId() {
    return taskId;
  }
}
