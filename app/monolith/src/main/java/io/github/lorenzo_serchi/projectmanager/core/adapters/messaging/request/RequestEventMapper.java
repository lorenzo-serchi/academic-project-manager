/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.AssignmentProgressReviewRequestedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestAcceptedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestCancelledDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestDeniedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.TaskAssignmentRequestedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.TeamJoinRequestedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.TeamVerificationRequestedDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.request.RequestTypeMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.AssignmentProgressReviewRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestAccepted;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestCancelled;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestDenied;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TaskAssignmentRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TeamJoinRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TeamVerificationRequested;

@ApplicationScoped
public class RequestEventMapper
    implements DomainEventMapper<RequestIdExt, RequestEvent, RequestEventDto> {

  private final RequestTypeMapper requestTypeMapper;

  @Inject
  public RequestEventMapper(@Nonnull RequestTypeMapper requestTypeMapper) {
    this.requestTypeMapper = requestTypeMapper;
  }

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
    return new AssignmentProgressReviewRequestedDto(
        assignmentProgressReviewRequested.id(),
        assignmentProgressReviewRequested.timestamp(),
        assignmentProgressReviewRequested.aggregateId().toString(),
        new AssignmentProgressReviewRequestedDto.Payload(
            assignmentProgressReviewRequested.assignmentId().toString(),
            assignmentProgressReviewRequested.spaceId().toString(),
            assignmentProgressReviewRequested.spaceName().getText(),
            assignmentProgressReviewRequested.message().getText(),
            assignmentProgressReviewRequested.requesterUserId().toString()));
  }

  private @Nonnull RequestAcceptedDto serializeEvent(@Nonnull RequestAccepted requestAccepted) {
    return new RequestAcceptedDto(
        requestAccepted.id(),
        requestAccepted.timestamp(),
        requestAccepted.aggregateId().toString(),
        new RequestAcceptedDto.Payload(
            requestTypeMapper.toDto(requestAccepted.requestType()),
            requestAccepted.requesterUserId().toString()));
  }

  private @Nonnull RequestDeniedDto serializeEvent(@Nonnull RequestDenied requestDenied) {
    return new RequestDeniedDto(
        requestDenied.id(),
        requestDenied.timestamp(),
        requestDenied.aggregateId().toString(),
        new RequestDeniedDto.Payload(
            requestDenied.reasonOfDenial() != null
                ? requestDenied.reasonOfDenial().getText()
                : null,
            requestDenied.requesterUserId().toString()));
  }

  private @Nonnull RequestCancelledDto serializeEvent(@Nonnull RequestCancelled requestCancelled) {
    return new RequestCancelledDto(
        requestCancelled.id(),
        requestCancelled.timestamp(),
        requestCancelled.aggregateId().toString(),
        new RequestCancelledDto.Payload(requestCancelled.requesterUserId().toString()));
  }

  private @Nonnull TaskAssignmentRequestedDto serializeEvent(
      @Nonnull TaskAssignmentRequested taskAssignmentRequested) {
    return new TaskAssignmentRequestedDto(
        taskAssignmentRequested.id(),
        taskAssignmentRequested.timestamp(),
        taskAssignmentRequested.aggregateId().toString(),
        new TaskAssignmentRequestedDto.Payload(
            taskAssignmentRequested.teamId().toString(),
            taskAssignmentRequested.taskId().toString(),
            taskAssignmentRequested.taskTitle().getText(),
            taskAssignmentRequested.spaceId().toString(),
            taskAssignmentRequested.spaceName().getText(),
            taskAssignmentRequested.message().getText(),
            taskAssignmentRequested.requesterUserId().toString()));
  }

  private @Nonnull TeamJoinRequestedDto serializeEvent(
      @Nonnull TeamJoinRequested teamJoinRequested) {
    return new TeamJoinRequestedDto(
        teamJoinRequested.id(),
        teamJoinRequested.timestamp(),
        teamJoinRequested.aggregateId().toString(),
        new TeamJoinRequestedDto.Payload(
            teamJoinRequested.teamId().toString(),
            teamJoinRequested.publishingConsent(),
            teamJoinRequested.spaceId().toString(),
            teamJoinRequested.spaceName().getText(),
            teamJoinRequested.message().getText(),
            teamJoinRequested.requesterUserId().toString()));
  }

  private @Nonnull TeamVerificationRequestedDto serializeEvent(
      @Nonnull TeamVerificationRequested teamVerificationRequested) {
    return new TeamVerificationRequestedDto(
        teamVerificationRequested.id(),
        teamVerificationRequested.timestamp(),
        teamVerificationRequested.aggregateId().toString(),
        new TeamVerificationRequestedDto.Payload(
            teamVerificationRequested.teamId().toString(),
            teamVerificationRequested.spaceId().toString(),
            teamVerificationRequested.spaceName().getText(),
            teamVerificationRequested.message().getText(),
            teamVerificationRequested.requesterUserId().toString()));
  }
}
