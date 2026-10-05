/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;

public abstract sealed class TaskEvent extends AbstractDomainEvent<TaskIdExt>
    permits LabelAssignedToTask, LabelRemovedFromTask, TaskCreated, TaskDrafted, TaskUnDrafted {

  TaskEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TaskIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
