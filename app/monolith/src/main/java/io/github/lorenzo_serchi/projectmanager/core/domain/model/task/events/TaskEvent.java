/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;

public abstract sealed class TaskEvent extends AbstractDomainEvent<TaskIdExt>
    permits LabelAssignedToTask, LabelRemovedFromTask, TaskCreated, TaskDrafted, TaskUnDrafted {

  TaskEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull TaskIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
