/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

public interface TaskQueryRepository extends QueryRepository<Task> {

  @Nonnull
  CursoredPage<TaskEntityDto> findAll(
      @Nonnull Query<Task, TaskCursor> query, @Nullable Integer statementSummaryCutoff);
}
