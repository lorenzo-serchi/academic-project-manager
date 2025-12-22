/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TaskAssigned extends TaskEvent {

  private final TeamId teamId;
  private final Set<UserId> advisorUserIds;

  TaskAssigned(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskId aggregateId,
      @Nonnull TeamId teamId,
      @Nonnull Set<UserId> advisorUserIds) {
    super(id, timestamp, aggregateId);
    this.teamId = teamId;
    this.advisorUserIds = Set.copyOf(advisorUserIds);
  }

  public TeamId teamId() {
    return teamId;
  }

  public Set<UserId> advisorUserIds() {
    return advisorUserIds;
  }
}
