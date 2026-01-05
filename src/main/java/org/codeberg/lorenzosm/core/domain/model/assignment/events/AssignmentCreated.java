/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class AssignmentCreated extends AssignmentEvent {

  private final TaskId taskId;
  private final TeamId teamId;
  private final Set<UserId> advisorUserIds;

  AssignmentCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentId aggregateId,
      @Nonnull TaskId taskId,
      @Nonnull TeamId teamId,
      @Nonnull Set<UserId> advisorUserIds) {
    super(id, timestamp, aggregateId);
    this.taskId = taskId;
    this.teamId = teamId;
    this.advisorUserIds = Set.copyOf(advisorUserIds);
  }

  public TaskId taskId() {
    return taskId;
  }

  public TeamId teamId() {
    return teamId;
  }

  public Set<UserId> advisorUserIds() {
    return advisorUserIds;
  }
}
