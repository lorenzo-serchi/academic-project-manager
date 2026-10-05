/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;

public final class TaskCreated extends TaskEvent {

  private final boolean drafted;

  TaskCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskIdExt aggregateId,
      boolean drafted) {
    super(id, timestamp, aggregateId);
    this.drafted = drafted;
  }

  public boolean drafted() {
    return drafted;
  }
}
