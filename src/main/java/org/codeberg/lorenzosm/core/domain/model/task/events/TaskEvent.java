/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public abstract sealed class TaskEvent extends AbstractDomainEvent<TaskId>
    permits TaskAssigned, TaskEnded, TaskProgressChanged, TaskPublished {

  protected TaskEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TaskId aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
