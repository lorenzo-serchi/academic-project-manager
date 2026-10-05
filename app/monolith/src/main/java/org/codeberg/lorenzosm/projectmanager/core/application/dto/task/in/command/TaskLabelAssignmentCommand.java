/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;

public record TaskLabelAssignmentCommand(@Nonnull TaskIdExt taskId, @Nonnull LabelIdExt labelId) {

  public TaskLabelAssignmentCommand {
    Objects.requireNonNull(taskId);
    Objects.requireNonNull(labelId);
  }
}
