/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class AssignmentEventFactory extends DomainEventFactory {

  private AssignmentEventFactory() {}

  public static AdvisorAdded advisorAdded(
      @Nonnull AssignmentId assignmentId, @Nonnull UserId advisorUserId) {
    return new AdvisorAdded(randomId(), Instant.now(), assignmentId, advisorUserId);
  }

  public static AdvisorRemoved advisorRemoved(
      @Nonnull AssignmentId assignmentId, @Nonnull UserId advisorUserId) {
    return new AdvisorRemoved(randomId(), Instant.now(), assignmentId, advisorUserId);
  }

  public static AssignmentEnded assignmentEnded(
      @Nonnull AssignmentId assignmentId, @Nonnull AssignmentScore score) {
    return new AssignmentEnded(randomId(), Instant.now(), assignmentId, score);
  }

  public static AssignmentCreated taskAssigned(
      @Nonnull AssignmentId assignmentId,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle taskTitle,
      @Nonnull TeamId teamId,
      @Nonnull Set<UserId> advisorUserIds) {
    return new AssignmentCreated(
        randomId(), Instant.now(), assignmentId, taskId, taskTitle, teamId, advisorUserIds);
  }

  public static AssignmentProgressChanged assignmentProgressChanged(
      @Nonnull AssignmentId assignmentId, @Nonnull AssignmentProgress progress) {
    return new AssignmentProgressChanged(randomId(), Instant.now(), assignmentId, progress);
  }

  public static AssignmentPublished assignmentPublished(@Nonnull AssignmentId assignmentId) {
    return new AssignmentPublished(randomId(), Instant.now(), assignmentId);
  }
}
