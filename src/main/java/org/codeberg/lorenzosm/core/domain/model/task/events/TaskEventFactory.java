/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.EventFactory;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TaskEventFactory extends EventFactory {

  private TaskEventFactory() {
  }

  public static TaskAssigned taskAssigned(
      @Nonnull TaskId taskId, @Nonnull TeamId teamId, @Nonnull Set<UserId> advisorUserIds) {
    return new TaskAssigned(randomId(), Instant.now(), taskId, teamId, advisorUserIds);
  }

  public static TaskProgressChanged taskProgressChanged(
      @Nonnull TaskId taskId, @Nonnull AssignmentProgress progress) {
    return new TaskProgressChanged(randomId(), Instant.now(), taskId, progress);
  }

  public static TaskEnded taskEnded(@Nonnull TaskId taskId, @Nonnull AssignmentScore score) {
    return new TaskEnded(randomId(), Instant.now(), taskId, score);
  }

  public static TaskPublished taskPublished(@Nonnull TaskId taskId) {
    return new TaskPublished(randomId(), Instant.now(), taskId);
  }
}
