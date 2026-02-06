/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

// FIXME: [Clean Architecture] put in TaskException. This exists solely to aid the Rest layer
// (maps to 404).
public class TaskNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "task.not_found";

  public TaskNotFoundException() {
    super(MESSAGE_ID);
  }

  public TaskNotFoundException(@Nonnull String taskId) {
    super(MESSAGE_ID, taskId);
  }

  public TaskNotFoundException(@Nonnull TaskId taskId) {
    super(MESSAGE_ID, taskId.asString());
  }
}
