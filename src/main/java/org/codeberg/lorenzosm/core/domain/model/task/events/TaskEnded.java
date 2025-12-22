/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public final class TaskEnded extends TaskEvent {

  private final AssignmentScore score;

  TaskEnded(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskId aggregateId,
      @Nonnull AssignmentScore score) {
    super(id, timestamp, aggregateId);
    this.score = score;
  }

  public AssignmentScore score() {
    return score;
  }
}
