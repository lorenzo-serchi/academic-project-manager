/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;

public record TaskLabelAssignmentCommand(@Nonnull TaskIdExt taskId, @Nonnull LabelIdExt labelId) {

  public TaskLabelAssignmentCommand {
    Objects.requireNonNull(taskId);
    Objects.requireNonNull(labelId);
  }
}
