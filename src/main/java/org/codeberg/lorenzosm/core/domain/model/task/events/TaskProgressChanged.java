/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public final class TaskProgressChanged extends TaskEvent {

  private final AssignmentProgress progress;

  TaskProgressChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskId aggregateId,
      @Nonnull AssignmentProgress progress) {
    super(id, timestamp, aggregateId);
    this.progress = progress;
  }

  public AssignmentProgress progress() {
    return progress;
  }
}
