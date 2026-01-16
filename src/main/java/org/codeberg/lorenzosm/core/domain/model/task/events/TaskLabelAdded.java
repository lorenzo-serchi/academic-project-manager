/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public final class TaskLabelAdded extends TaskEvent {

  private final LabelId labelId;

  TaskLabelAdded(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskId aggregateId,
      @Nonnull LabelId labelId) {
    super(id, timestamp, aggregateId);
    this.labelId = labelId;
  }

  public @Nonnull LabelId labelId() {
    return labelId;
  }
}
