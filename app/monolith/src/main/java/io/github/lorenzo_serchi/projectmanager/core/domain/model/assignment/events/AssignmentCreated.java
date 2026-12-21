/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class AssignmentCreated extends AssignmentEvent {

  private final TaskIdExt taskId;
  private final TaskTitle taskTitle;
  private final TeamIdExt teamId;
  private final Set<UserIdExt> advisorUserIds;

  AssignmentCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      @Nonnull TaskIdExt taskId,
      @Nonnull TaskTitle taskTitle,
      @Nonnull TeamIdExt teamId,
      @Nonnull Set<UserIdExt> advisorUserIds) {
    super(id, timestamp, aggregateId);
    this.taskId = taskId;
    this.taskTitle = taskTitle;
    this.teamId = teamId;
    this.advisorUserIds = Set.copyOf(advisorUserIds);
  }

  public TaskIdExt taskId() {
    return taskId;
  }

  public TaskTitle taskTitle() {
    return taskTitle;
  }

  public TeamIdExt teamId() {
    return teamId;
  }

  public Set<UserIdExt> advisorUserIds() {
    return advisorUserIds;
  }
}
