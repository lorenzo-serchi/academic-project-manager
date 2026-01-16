/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEndedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentProgressChangedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentPublishedDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentCreated;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEnded;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentProgressChanged;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentPublished;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class AssignmentEventMapper
    implements DomainEventMapper<AssignmentId, AssignmentEvent, AssignmentEventDto> {

  @Override
  public @Nonnull AssignmentEventDto toDto(@Nonnull AssignmentEvent event) {
    return switch (event) {
      case AssignmentCreated assignmentCreated -> toDto(assignmentCreated);
      case AssignmentEnded assignmentEnded -> toDto(assignmentEnded);
      case AssignmentProgressChanged assignmentProgressChanged -> toDto(assignmentProgressChanged);
      case AssignmentPublished taskPublished -> toDto(taskPublished);
    };
  }

  private @Nonnull AssignmentCreatedDto toDto(@Nonnull AssignmentCreated assignmentCreated) {
    final var payload =
        new AssignmentCreatedDto.Payload(
            assignmentCreated.teamId().asString(),
            assignmentCreated.advisorUserIds().stream()
                .map(UserId::asString)
                .collect(Collectors.toSet()));
    return new AssignmentCreatedDto(
        assignmentCreated.id(),
        assignmentCreated.timestamp(),
        assignmentCreated.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentEndedDto toDto(@Nonnull AssignmentEnded assignmentEnded) {
    final var payload =
        new AssignmentEndedDto.Payload(assignmentEnded.score().getValue(), assignmentEnded.score().getHonors());
    return new AssignmentEndedDto(
        assignmentEnded.id(),
        assignmentEnded.timestamp(),
        assignmentEnded.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentProgressChangedDto toDto(@Nonnull AssignmentProgressChanged assignmentProgressChanged) {
    final var payload =
        new AssignmentProgressChangedDto.Payload(assignmentProgressChanged.progress().getPercentage());
    return new AssignmentProgressChangedDto(
        assignmentProgressChanged.id(),
        assignmentProgressChanged.timestamp(),
        assignmentProgressChanged.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentPublishedDto toDto(@Nonnull AssignmentPublished taskPublished) {
    return new AssignmentPublishedDto(
        taskPublished.id(), taskPublished.timestamp(), taskPublished.aggregateId().asString());
  }
}
