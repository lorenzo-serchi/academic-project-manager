/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public class TaskNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "task.not_found";

  public TaskNotFoundException(@Nonnull String taskId) {
    super(MESSAGE_ID, taskId);
  }

  public TaskNotFoundException(@Nonnull TaskId taskId) {
    super(MESSAGE_ID, taskId.asString());
  }
}
