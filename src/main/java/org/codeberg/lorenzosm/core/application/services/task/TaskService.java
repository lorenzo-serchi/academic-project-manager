/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

public interface TaskService {

  @Nonnull
  TaskDto createTask(@Nonnull CreateTaskCommand createCommand);

  @Nonnull
  AssignmentDto assignTask(@Nonnull AssignTaskCommand assignCommand);

  @Nonnull CursoredPageDto<TaskSummaryDto> listTasks(@Nonnull Query<Task> query);

  @Nonnull TaskDto getTask(@Nonnull GetTaskQuery query);
}
