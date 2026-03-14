/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.AddLabelToTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

public interface TaskService extends ApplicationService<Task> {

  @Nonnull
  TaskDto createTask(@Nonnull CreateTaskCommand createCommand);

  @Nonnull
  CursoredPageDto<TaskSummaryDto> listTasks(@Nonnull Query<Task, TaskCursor> query);

  @Nonnull
  TaskDto getTask(@Nonnull GetTaskQuery query);

  @Nonnull
  Set<LabelSummaryDto> addLabelToTask(@Nonnull AddLabelToTaskCommand command);
}
