/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AdvisorAddedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AdvisorRemovedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEndedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentProgressChangedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentPublishedDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AdvisorAdded;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AdvisorRemoved;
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
      case AdvisorAdded advisorAdded -> serializeEvent(advisorAdded);
      case AdvisorRemoved advisorRemoved -> serializeEvent(advisorRemoved);
      case AssignmentCreated assignmentCreated -> serializeEvent(assignmentCreated);
      case AssignmentEnded assignmentEnded -> serializeEvent(assignmentEnded);
      case AssignmentProgressChanged assignmentProgressChanged ->
          serializeEvent(assignmentProgressChanged);
      case AssignmentPublished taskPublished -> serializeEvent(taskPublished);
    };
  }

  private @Nonnull AdvisorAddedDto serializeEvent(@Nonnull AdvisorAdded advisorAdded) {
    final var payload = new AdvisorAddedDto.Payload(advisorAdded.advisorUserId().asString());
    return new AdvisorAddedDto(
        advisorAdded.id(),
        advisorAdded.timestamp(),
        advisorAdded.aggregateId().asString(),
        payload);
  }

  private @Nonnull AdvisorRemovedDto serializeEvent(@Nonnull AdvisorRemoved advisorRemoved) {
    final var payload = new AdvisorRemovedDto.Payload(advisorRemoved.advisorUserId().asString());
    return new AdvisorRemovedDto(
        advisorRemoved.id(),
        advisorRemoved.timestamp(),
        advisorRemoved.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentCreatedDto serializeEvent(
      @Nonnull AssignmentCreated assignmentCreated) {
    final var payload =
        new AssignmentCreatedDto.Payload(
            assignmentCreated.taskId().asString(),
            assignmentCreated.taskTitle().getText(),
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

  private @Nonnull AssignmentEndedDto serializeEvent(@Nonnull AssignmentEnded assignmentEnded) {
    final var payload =
        new AssignmentEndedDto.Payload(
            assignmentEnded.score().getValue(), assignmentEnded.score().getHonors());
    return new AssignmentEndedDto(
        assignmentEnded.id(),
        assignmentEnded.timestamp(),
        assignmentEnded.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentProgressChangedDto serializeEvent(
      @Nonnull AssignmentProgressChanged assignmentProgressChanged) {
    final var payload =
        new AssignmentProgressChangedDto.Payload(
            assignmentProgressChanged.progress().getPercentage());
    return new AssignmentProgressChangedDto(
        assignmentProgressChanged.id(),
        assignmentProgressChanged.timestamp(),
        assignmentProgressChanged.aggregateId().asString(),
        payload);
  }

  private @Nonnull AssignmentPublishedDto serializeEvent(
      @Nonnull AssignmentPublished taskPublished) {
    return new AssignmentPublishedDto(
        taskPublished.id(), taskPublished.timestamp(), taskPublished.aggregateId().asString());
  }
}
