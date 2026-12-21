/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.LabelAssignedToTaskDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.LabelRemovedFromTaskDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskDraftedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskUnDraftedDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TaskStatusMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.LabelAssignedToTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.LabelRemovedFromTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskDrafted;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskUnDrafted;

@ApplicationScoped
public class TaskEventMapper implements DomainEventMapper<TaskIdExt, TaskEvent, TaskEventDto> {

  private final TaskStatusMapper taskStatusMapper;

  @Inject
  public TaskEventMapper(@Nonnull TaskStatusMapper taskStatusMapper) {
    this.taskStatusMapper = taskStatusMapper;
  }

  @Override
  public @Nonnull TaskEventDto toDto(@Nonnull TaskEvent event) {
    return switch (event) {
      case TaskCreated taskCreated -> serializeEvent(taskCreated);
      case LabelAssignedToTask labelAssignedToTask -> serializeEvent(labelAssignedToTask);
      case LabelRemovedFromTask labelRemovedFromTask -> serializeEvent(labelRemovedFromTask);
      case TaskDrafted taskDrafted -> serializeEvent(taskDrafted);
      case TaskUnDrafted taskUnDrafted -> serializeEvent(taskUnDrafted);
    };
  }

  private @Nonnull TaskCreatedDto serializeEvent(@Nonnull TaskCreated taskCreated) {
    return new TaskCreatedDto(
        taskCreated.id(),
        taskCreated.timestamp(),
        taskCreated.aggregateId().toString(),
        new TaskCreatedDto.Payload(taskCreated.drafted()));
  }

  private @Nonnull LabelAssignedToTaskDto serializeEvent(
      @Nonnull LabelAssignedToTask labelAssignedToTask) {
    return new LabelAssignedToTaskDto(
        labelAssignedToTask.id(),
        labelAssignedToTask.timestamp(),
        labelAssignedToTask.aggregateId().toString(),
        new LabelAssignedToTaskDto.Payload(labelAssignedToTask.labelId().toString()));
  }

  private @Nonnull LabelRemovedFromTaskDto serializeEvent(
      @Nonnull LabelRemovedFromTask labelRemovedFromTask) {
    return new LabelRemovedFromTaskDto(
        labelRemovedFromTask.id(),
        labelRemovedFromTask.timestamp(),
        labelRemovedFromTask.aggregateId().toString(),
        new LabelRemovedFromTaskDto.Payload(labelRemovedFromTask.labelId().toString()));
  }

  private @Nonnull TaskDraftedDto serializeEvent(@Nonnull TaskDrafted taskDrafted) {
    return new TaskDraftedDto(
        taskDrafted.id(),
        taskDrafted.timestamp(),
        taskDrafted.aggregateId().toString(),
        new TaskDraftedDto.Payload(taskStatusMapper.toAppDto(taskDrafted.previousStatus())));
  }

  private @Nonnull TaskUnDraftedDto serializeEvent(@Nonnull TaskUnDrafted taskUnDrafted) {
    return new TaskUnDraftedDto(
        taskUnDrafted.id(),
        taskUnDrafted.timestamp(),
        taskUnDrafted.aggregateId().toString(),
        new TaskUnDraftedDto.Payload(taskStatusMapper.toAppDto(taskUnDrafted.currentStatus())));
  }
}
