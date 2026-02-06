/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.AssignmentProgressReviewRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.AssignmentProgressReviewRequestedDto.Payload;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestAcceptedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestCancelledDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestDeniedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TaskAssignmentRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TeamJoinRequestedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.TeamVerificationRequestedDto;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.events.AssignmentProgressReviewRequested;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestAccepted;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestCancelled;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestDenied;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEvent;
import org.codeberg.lorenzosm.core.domain.model.request.events.TaskAssignmentRequested;
import org.codeberg.lorenzosm.core.domain.model.request.events.TeamJoinRequested;
import org.codeberg.lorenzosm.core.domain.model.request.events.TeamVerificationRequested;

@Dependent
public class RequestEventMapper
    implements DomainEventMapper<RequestId, RequestEvent, RequestEventDto> {

  @Override
  public @Nonnull RequestEventDto toDto(@Nonnull RequestEvent event) {
    return switch (event) {
      case AssignmentProgressReviewRequested assignmentProgressReviewRequested ->
          serializeEvent(assignmentProgressReviewRequested);
      case RequestAccepted requestAccepted -> serializeEvent(requestAccepted);
      case RequestDenied requestDenied -> serializeEvent(requestDenied);
      case RequestCancelled requestCancelled -> serializeEvent(requestCancelled);
      case TaskAssignmentRequested taskAssignmentRequested ->
          serializeEvent(taskAssignmentRequested);
      case TeamJoinRequested teamJoinRequested -> serializeEvent(teamJoinRequested);
      case TeamVerificationRequested teamVerificationRequested ->
          serializeEvent(teamVerificationRequested);
    };
  }

  private @Nonnull AssignmentProgressReviewRequestedDto serializeEvent(
      @Nonnull AssignmentProgressReviewRequested assignmentProgressReviewRequested) {
    final var payload =
        new Payload(
            assignmentProgressReviewRequested.assignmentId().asString(),
            assignmentProgressReviewRequested.spaceId().asString(),
            assignmentProgressReviewRequested.spaceName().getText(),
            assignmentProgressReviewRequested.message().getText(),
            assignmentProgressReviewRequested.requesterUserId().asString());
    return new AssignmentProgressReviewRequestedDto(
        assignmentProgressReviewRequested.id(),
        assignmentProgressReviewRequested.timestamp(),
        assignmentProgressReviewRequested.aggregateId().asString(),
        payload);
  }

  private @Nonnull RequestAcceptedDto serializeEvent(@Nonnull RequestAccepted requestAccepted) {
    final var payload =
        new RequestAcceptedDto.Payload(requestAccepted.requesterUserId().asString());
    return new RequestAcceptedDto(
        requestAccepted.id(),
        requestAccepted.timestamp(),
        requestAccepted.aggregateId().asString(),
        payload);
  }

  private @Nonnull RequestDeniedDto serializeEvent(@Nonnull RequestDenied requestDenied) {
    final var payload =
        new RequestDeniedDto.Payload(
            requestDenied.reasonOfDenial().getText(), requestDenied.requesterUserId().asString());
    return new RequestDeniedDto(
        requestDenied.id(),
        requestDenied.timestamp(),
        requestDenied.aggregateId().asString(),
        payload);
  }

  private @Nonnull RequestCancelledDto serializeEvent(@Nonnull RequestCancelled requestCancelled) {
    final var payload =
        new RequestCancelledDto.Payload(requestCancelled.requesterUserId().asString());
    return new RequestCancelledDto(
        requestCancelled.id(),
        requestCancelled.timestamp(),
        requestCancelled.aggregateId().asString(),
        payload);
  }

  private @Nonnull TaskAssignmentRequestedDto serializeEvent(
      @Nonnull TaskAssignmentRequested taskAssignmentRequested) {
    final var payload =
        new TaskAssignmentRequestedDto.Payload(
            taskAssignmentRequested.teamId().asString(),
            taskAssignmentRequested.taskId().asString(),
            taskAssignmentRequested.taskTitle().getText(),
            taskAssignmentRequested.spaceId().asString(),
            taskAssignmentRequested.spaceName().getText(),
            taskAssignmentRequested.message().getText(),
            taskAssignmentRequested.requesterUserId().asString());
    return new TaskAssignmentRequestedDto(
        taskAssignmentRequested.id(),
        taskAssignmentRequested.timestamp(),
        taskAssignmentRequested.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamJoinRequestedDto serializeEvent(
      @Nonnull TeamJoinRequested teamJoinRequested) {
    final var payload =
        new TeamJoinRequestedDto.Payload(
            teamJoinRequested.teamId().asString(),
            teamJoinRequested.publishingConsent(),
            teamJoinRequested.spaceId().asString(),
            teamJoinRequested.spaceName().getText(),
            teamJoinRequested.message().getText(),
            teamJoinRequested.requesterUserId().asString());
    return new TeamJoinRequestedDto(
        teamJoinRequested.id(),
        teamJoinRequested.timestamp(),
        teamJoinRequested.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamVerificationRequestedDto serializeEvent(
      @Nonnull TeamVerificationRequested teamVerificationRequested) {
    final var payload =
        new TeamVerificationRequestedDto.Payload(
            teamVerificationRequested.teamId().asString(),
            teamVerificationRequested.spaceId().asString(),
            teamVerificationRequested.spaceName().getText(),
            teamVerificationRequested.message().getText(),
            teamVerificationRequested.requesterUserId().asString());
    return new TeamVerificationRequestedDto(
        teamVerificationRequested.id(),
        teamVerificationRequested.timestamp(),
        teamVerificationRequested.aggregateId().asString(),
        payload);
  }
}
