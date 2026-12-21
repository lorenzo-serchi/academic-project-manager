/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;

public record TaskFetchQuery(@Nonnull TaskIdExt taskId, @Nonnull TaskFetchOptions fetchOptions) {

  public TaskFetchQuery {
    Objects.requireNonNull(taskId);
    Objects.requireNonNull(fetchOptions);
  }
}
