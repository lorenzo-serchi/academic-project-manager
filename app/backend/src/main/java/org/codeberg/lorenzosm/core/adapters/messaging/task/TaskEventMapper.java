/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskLabelAddedDto;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskLabelAdded;

@Dependent
public class TaskEventMapper implements DomainEventMapper<TaskId, TaskEvent, TaskEventDto> {

  @Override
  public @Nonnull TaskEventDto toDto(@Nonnull TaskEvent event) {
    return switch (event) {
      case TaskLabelAdded taskLabelAdded -> serializeEvent(taskLabelAdded);
    };
  }

  private @Nonnull TaskLabelAddedDto serializeEvent(@Nonnull TaskLabelAdded taskLabelAdded) {
    final var payload = new TaskLabelAddedDto.Payload(taskLabelAdded.labelId().asString());
    return new TaskLabelAddedDto(
        taskLabelAdded.id(),
        taskLabelAdded.timestamp(),
        taskLabelAdded.aggregateId().asString(),
        payload);
  }
}
