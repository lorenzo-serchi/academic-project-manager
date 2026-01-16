/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public record AddLabelToTaskCommand(@Nonnull TaskId taskId, @Nonnull LabelId labelId) {

  public AddLabelToTaskCommand {
    Objects.requireNonNull(taskId);
    Objects.requireNonNull(labelId);
  }
}
