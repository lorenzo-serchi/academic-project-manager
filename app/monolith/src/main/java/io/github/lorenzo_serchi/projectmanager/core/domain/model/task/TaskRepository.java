/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task.TaskLoadableField;

public interface TaskRepository extends Repository<Task, TaskIdExt, TaskLoadableField> {

  /**
   * Adds the {@code taskLabelAssignment} and updates the task's {@code labelsCount}.
   *
   * @throws TaskException if {@code labelsCount} would exceed {@code labelsLimit}.
   */
  void addTaskLabelAssignment(@Nonnull TaskLabelAssignment taskLabelAssignment, int labelsLimit);

  /**
   * Removes the {@code TaskLabelAssignment} identified by {@code task} and {@code label}, and
   * updates the task's {@code labelsCount}.
   */
  void removeTaskLabelAssignment(@Nonnull Task task, @Nonnull Label label);
}
