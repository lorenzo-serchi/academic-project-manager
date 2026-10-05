/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskStatus;

public final class TaskDrafted extends TaskEvent {

  private final TaskStatus previousStatus;

  public TaskDrafted(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskIdExt aggregateId,
      @Nonnull TaskStatus previousStatus) {
    super(id, timestamp, aggregateId);
    this.previousStatus = previousStatus;
  }

  public @Nonnull TaskStatus previousStatus() {
    return previousStatus;
  }
}
