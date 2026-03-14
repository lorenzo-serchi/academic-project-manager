/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;

// FIXME: [Clean Architecture] put in TaskException. This exists solely to aid the Rest layer
// (maps to 409).
public class TaskExistsException extends EntityExistsException {

  private TaskExistsException(@Nonnull TaskExistsError spaceExistsError, Serializable... args) {
    super(spaceExistsError, args);
  }

  public static @Nonnull TaskExistsException ofTaskTitle(@Nonnull TaskTitle title) {
    return new TaskExistsException(TaskExistsError.TASK_TITLE, title.getText());
  }

  public enum TaskExistsError implements EntityExistsError {
    TASK_TITLE("task.title.exists");

    private final String errorId;

    TaskExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
