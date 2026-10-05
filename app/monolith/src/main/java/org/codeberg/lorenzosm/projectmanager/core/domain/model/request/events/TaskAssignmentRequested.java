/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public final class TaskAssignmentRequested extends RequestEvent {

  private final TeamIdExt teamId;
  private final TaskIdExt taskId;
  private final TaskTitle taskTitle;
  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  TaskAssignmentRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserIdExt requesterUserId,
      @Nonnull TeamIdExt teamId,
      @Nonnull TaskIdExt taskId,
      @Nonnull TaskTitle taskTitle) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.teamId = teamId;
    this.taskId = taskId;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
    this.taskTitle = taskTitle;
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public @Nonnull TaskIdExt taskId() {
    return taskId;
  }

  public @Nonnull TaskTitle taskTitle() {
    return taskTitle;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
