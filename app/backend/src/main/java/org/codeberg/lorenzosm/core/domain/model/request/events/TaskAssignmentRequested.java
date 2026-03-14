/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TaskAssignmentRequested extends RequestEvent {

  private final TeamId teamId;
  private final TaskId taskId;
  private final TaskTitle taskTitle;
  private final SpaceId spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  TaskAssignmentRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle taskTitle) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.teamId = teamId;
    this.taskId = taskId;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
    this.taskTitle = taskTitle;
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public @Nonnull TaskId taskId() {
    return taskId;
  }

  public @Nonnull TaskTitle taskTitle() {
    return taskTitle;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
