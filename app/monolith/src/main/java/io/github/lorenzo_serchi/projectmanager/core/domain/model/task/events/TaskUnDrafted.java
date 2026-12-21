/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatus;

public final class TaskUnDrafted extends TaskEvent {

  private final TaskStatus currentStatus;

  public TaskUnDrafted(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskIdExt aggregateId,
      @Nonnull TaskStatus currentStatus) {
    super(id, timestamp, aggregateId);
    this.currentStatus = currentStatus;
  }

  public @Nonnull TaskStatus currentStatus() {
    return currentStatus;
  }
}
