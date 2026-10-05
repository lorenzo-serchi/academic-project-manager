/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;

public final class LabelRemovedFromTask extends TaskEvent {

  private final LabelIdExt labelId;

  LabelRemovedFromTask(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TaskIdExt aggregateId,
      @Nonnull LabelIdExt labelId) {
    super(id, timestamp, aggregateId);
    this.labelId = Objects.requireNonNull(labelId);
  }

  public @Nonnull LabelIdExt labelId() {
    return labelId;
  }
}
