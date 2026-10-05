/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;

public record TaskFetchQuery(@Nonnull TaskIdExt taskId, @Nonnull TaskFetchOptions fetchOptions) {

  public TaskFetchQuery {
    Objects.requireNonNull(taskId);
    Objects.requireNonNull(fetchOptions);
  }
}
