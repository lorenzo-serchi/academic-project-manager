/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatus;

public final class TaskEventFactory extends DomainEventFactory {

  private TaskEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TaskCreated taskCreated(@Nonnull Task task) {
    return new TaskCreated(randomId(), task.getCreatedAt(), task.getTaskId(), task.isDrafted());
  }

  public static @Nonnull TaskDrafted taskDrafted(
      @Nonnull Task task, @Nonnull TaskStatus previousStatus) {
    return new TaskDrafted(randomId(), task.getCreatedAt(), task.getTaskId(), previousStatus);
  }

  public static @Nonnull TaskUnDrafted taskUnDrafted(
      @Nonnull Task task, @Nonnull TaskStatus previousStatus) {
    return new TaskUnDrafted(randomId(), task.getCreatedAt(), task.getTaskId(), previousStatus);
  }

  /**
   * <strong>Performance note</strong>: {@code taskLabelAssignment} is expected to be loaded with
   * its {@code task} and {@code label}.
   */
  public static @Nonnull LabelAssignedToTask taskLabelAssigned(
      @Nonnull TaskLabelAssignment taskLabelAssignment, @Nonnull Instant timestamp) {
    return new LabelAssignedToTask(
        randomId(),
        timestamp,
        taskLabelAssignment.getTask().getTaskId(),
        taskLabelAssignment.getLabel().getLabelId());
  }

  public static @Nonnull LabelRemovedFromTask taskLabelRemoved(
      @Nonnull Task task, @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelRemovedFromTask(randomId(), timestamp, task.getTaskId(), label.getLabelId());
  }
}
