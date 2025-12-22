/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskAssignedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskEndedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskProgressChangedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskPublishedDto;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskAssigned;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEnded;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskProgressChanged;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskPublished;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class TaskEventMapper {

  public @Nonnull TaskEventDto toDto(@Nonnull TaskEvent event) {
    return switch (event) {
      case TaskAssigned taskAssigned -> toDto(taskAssigned);
      case TaskEnded taskEnded -> toDto(taskEnded);
      case TaskProgressChanged taskProgressChanged -> toDto(taskProgressChanged);
      case TaskPublished taskPublished -> toDto(taskPublished);
    };
  }

  private @Nonnull TaskAssignedDto toDto(@Nonnull TaskAssigned taskAssigned) {
    final var payload =
        new TaskAssignedDto.Payload(
            taskAssigned.teamId().asString(),
            taskAssigned.advisorUserIds().stream()
                .map(UserId::asString)
                .collect(Collectors.toSet()));
    return new TaskAssignedDto(
        taskAssigned.id(),
        taskAssigned.timestamp(),
        taskAssigned.aggregateId().asString(),
        payload);
  }

  private @Nonnull TaskEndedDto toDto(@Nonnull TaskEnded taskEnded) {
    final var payload =
        new TaskEndedDto.Payload(taskEnded.score().getValue(), taskEnded.score().getHonors());
    return new TaskEndedDto(
        taskEnded.id(),
        taskEnded.timestamp(),
        taskEnded.aggregateId().asString(),
        payload);
  }

  private @Nonnull TaskProgressChangedDto toDto(@Nonnull TaskProgressChanged taskProgressChanged) {
    final var payload =
        new TaskProgressChangedDto.Payload(taskProgressChanged.progress().getPercentage());
    return new TaskProgressChangedDto(
        taskProgressChanged.id(),
        taskProgressChanged.timestamp(),
        taskProgressChanged.aggregateId().asString(),
        payload);
  }

  private @Nonnull TaskPublishedDto toDto(@Nonnull TaskPublished taskPublished) {
    return new TaskPublishedDto(
        taskPublished.id(), taskPublished.timestamp(), taskPublished.aggregateId().asString());
  }
}
