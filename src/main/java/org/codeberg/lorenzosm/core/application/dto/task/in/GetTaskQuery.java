/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public record GetTaskQuery(@Nonnull TaskId taskId, boolean includeAssignment) {

  public GetTaskQuery {
    Objects.requireNonNull(taskId);
  }
}
