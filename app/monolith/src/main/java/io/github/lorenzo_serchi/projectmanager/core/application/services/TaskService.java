/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public interface TaskService extends ApplicationService<Task> {

  @Nonnull
  TaskDto createTask(
      @Nonnull TaskCreationCommand creationCmd, @Nonnull TaskFetchOptions fetchOptions);

  @Nonnull
  TaskDto updateTask(@Nonnull TaskUpdateCommand updateCmd, @Nonnull TaskFetchOptions fetchOptions);

  void addLabelToTask(@Nonnull TaskLabelAssignmentCommand command);

  void removeLabelFromTask(@Nonnull TaskLabelAssignmentCommand command);

  void tombstoneTask(@Nonnull TaskIdExt taskId);

  @Nonnull
  CursoredPageDto<TaskDto> listTasks(@Nonnull TaskListQuery query);

  @Nonnull
  TaskDto getTask(@Nonnull TaskFetchQuery query);

  @Nonnull
  TaskCapabilities<DomainCapability> getCapabilities(
      @Nonnull TaskIdExt taskId, @Nullable UserIdExt userId);
}
