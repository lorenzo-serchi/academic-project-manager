/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public final class TaskEventFactory extends DomainEventFactory {

  private TaskEventFactory() {}

  public static @Nonnull TaskLabelAdded taskLabelAdded(
      @Nonnull TaskId taskId, @Nonnull LabelId labelId) {
    return new TaskLabelAdded(randomId(), Instant.now(), taskId, labelId);
  }
}
