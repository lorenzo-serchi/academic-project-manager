/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AdvisorAddedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AdvisorAddedDto.Payload;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AdvisorRemovedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentEndedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentProgressChangedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentPublishedStatusChangedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentScoreChangedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentTombstonedDto;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.AssignmentScoreMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.AssignmentStatusMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AdvisorAdded;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AdvisorRemoved;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEnded;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentProgressChanged;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentPublishedStatusChanged;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentScoreChanged;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentTombstoned;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class AssignmentEventMapper
    implements DomainEventMapper<AssignmentIdExt, AssignmentEvent, AssignmentEventDto> {

  private final AssignmentScoreMapper assignmentScoreMapper;
  private final AssignmentStatusMapper assignmentStatusMapper;

  @Inject
  public AssignmentEventMapper(
      @Nonnull AssignmentScoreMapper assignmentScoreMapper,
      @Nonnull AssignmentStatusMapper assignmentStatusMapper) {
    this.assignmentScoreMapper = assignmentScoreMapper;
    this.assignmentStatusMapper = assignmentStatusMapper;
  }

  @Override
  public @Nonnull AssignmentEventDto toDto(@Nonnull AssignmentEvent event) {
    return switch (event) {
      case AdvisorAdded advisorAdded -> serializeEvent(advisorAdded);
      case AdvisorRemoved advisorRemoved -> serializeEvent(advisorRemoved);
      case AssignmentCreated assignmentCreated -> serializeEvent(assignmentCreated);
      case AssignmentEnded assignmentEnded -> serializeEvent(assignmentEnded);
      case AssignmentProgressChanged assignmentProgressChanged ->
          serializeEvent(assignmentProgressChanged);
      case AssignmentPublishedStatusChanged taskPublished -> serializeEvent(taskPublished);
      case AssignmentScoreChanged assignmentScoreChanged -> serializeEvent(assignmentScoreChanged);
      case AssignmentTombstoned assignmentTombstoned -> serializeEvent(assignmentTombstoned);
    };
  }

  private @Nonnull AdvisorAddedDto serializeEvent(@Nonnull AdvisorAdded advisorAdded) {
    return new AdvisorAddedDto(
        advisorAdded.id(),
        advisorAdded.timestamp(),
        advisorAdded.aggregateId().toString(),
        new Payload(advisorAdded.advisorUserId().toString()));
  }

  private @Nonnull AdvisorRemovedDto serializeEvent(@Nonnull AdvisorRemoved advisorRemoved) {
    return new AdvisorRemovedDto(
        advisorRemoved.id(),
        advisorRemoved.timestamp(),
        advisorRemoved.aggregateId().toString(),
        new AdvisorRemovedDto.Payload(advisorRemoved.advisorUserId().toString()));
  }

  private @Nonnull AssignmentCreatedDto serializeEvent(
      @Nonnull AssignmentCreated assignmentCreated) {
    return new AssignmentCreatedDto(
        assignmentCreated.id(),
        assignmentCreated.timestamp(),
        assignmentCreated.aggregateId().toString(),
        new AssignmentCreatedDto.Payload(
            assignmentCreated.taskId().toString(),
            assignmentCreated.taskTitle().getText(),
            assignmentCreated.teamId().toString(),
            assignmentCreated.advisorUserIds().stream()
                .map(UserIdExt::toString)
                .collect(Collectors.toSet())));
  }

  private @Nonnull AssignmentEndedDto serializeEvent(@Nonnull AssignmentEnded assignmentEnded) {
    return new AssignmentEndedDto(
        assignmentEnded.id(),
        assignmentEnded.timestamp(),
        assignmentEnded.aggregateId().toString(),
        new AssignmentEndedDto.Payload(
            assignmentEnded.score().getValue(), assignmentEnded.score().getHonors()));
  }

  private @Nonnull AssignmentProgressChangedDto serializeEvent(
      @Nonnull AssignmentProgressChanged assignmentProgressChanged) {
    return new AssignmentProgressChangedDto(
        assignmentProgressChanged.id(),
        assignmentProgressChanged.timestamp(),
        assignmentProgressChanged.aggregateId().toString(),
        new AssignmentProgressChangedDto.Payload(
            assignmentProgressChanged.progress().getPercentage()));
  }

  private @Nonnull AssignmentPublishedStatusChangedDto serializeEvent(
      @Nonnull AssignmentPublishedStatusChanged taskPublished) {
    return new AssignmentPublishedStatusChangedDto(
        taskPublished.id(),
        taskPublished.timestamp(),
        taskPublished.aggregateId().toString(),
        new AssignmentPublishedStatusChangedDto.Payload(taskPublished.published()));
  }

  private @Nonnull AssignmentScoreChangedDto serializeEvent(
      @Nonnull AssignmentScoreChanged scoreChanged) {
    return new AssignmentScoreChangedDto(
        scoreChanged.id(),
        scoreChanged.timestamp(),
        scoreChanged.aggregateId().toString(),
        new AssignmentScoreChangedDto.Payload(
            assignmentScoreMapper.toAppDto(scoreChanged.score())));
  }

  private @Nonnull AssignmentTombstonedDto serializeEvent(
      @Nonnull AssignmentTombstoned assignmentTombstoned) {
    return new AssignmentTombstonedDto(
        assignmentTombstoned.id(),
        assignmentTombstoned.timestamp(),
        assignmentTombstoned.aggregateId().toString(),
        new AssignmentTombstonedDto.Payload(
            assignmentStatusMapper.toAppDto(assignmentTombstoned.status())));
  }
}
