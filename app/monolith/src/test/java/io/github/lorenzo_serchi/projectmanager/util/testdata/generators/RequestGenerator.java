/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TaskAssignmentRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TeamJoinRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TeamJoinRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.RequestDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.TeamJoinRequestDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.RequestModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class RequestGenerator {

  private final RequestDomainService requestDomainService;
  private final TeamJoinRequestDomainService teamJoinRequestDomainService;
  private final RequestEventPublisher requestEventPublisher;

  @Inject
  public RequestGenerator(
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull TeamJoinRequestDomainService teamJoinRequestDomainService,
      @Nonnull RequestEventPublisher requestEventPublisher) {
    this.requestDomainService = requestDomainService;
    this.teamJoinRequestDomainService = teamJoinRequestDomainService;
    this.requestEventPublisher = requestEventPublisher;
  }

  public <B extends TeamJoinRequestCreationCmd.Builder<B>>
      @Nonnull B generateTeamJoinRequestCreationCmd(
          @Nonnull Team team, @Nonnull SpaceMember requester, @Nonnull RequestModel requestModel) {
    final ModelGenerator<RequestModel> modelGenerator = ModelGenerator.fromModel(requestModel);
    //noinspection unchecked
    return (B)
        TeamJoinRequestCreationCmd.newBuilder()
            .teamId(team.getTeamId())
            .publishingConsent(modelGenerator.generateField(RequestModel::publishingConsent))
            .message(modelGenerator.generateField(RequestModel::message))
            .requesterUserId(requester.getUserId());
  }

  public <B extends TaskAssignmentRequestCreationCmd.Builder<B>>
      @Nonnull B generateTaskAssignmentRequestCreationCmd(
          @Nonnull Task task,
          @Nonnull Team team,
          @Nonnull SpaceMember requester,
          @Nonnull RequestModel requestModel) {
    final ModelGenerator<RequestModel> modelGenerator = ModelGenerator.fromModel(requestModel);
    //noinspection unchecked
    return (B)
        TaskAssignmentRequestCreationCmd.newBuilder()
            .taskId(task.getTaskId())
            .teamId(team.getTeamId())
            .message(modelGenerator.generateField(RequestModel::message))
            .requesterUserId(requester.getUserId());
  }

  public <B extends TeamJoinRequestReviewCmd.Builder<B>>
      @Nonnull TeamJoinRequestReviewCmd.Builder<B> generateTeamJoinRequestReviewCmd(
          @Nonnull TeamJoinRequest teamJoinRequest,
          @Nonnull SpaceMember teamLeader,
          @Nonnull RequestModel requestModel) {
    final ModelGenerator<RequestModel> modelGenerator = ModelGenerator.fromModel(requestModel);
    final boolean accepted = modelGenerator.generateField(RequestModel::accepting);
    final var review =
        TeamJoinRequestReviewCmd.newBuilder()
            .requestId(teamJoinRequest.getRequestId())
            .accepted(accepted)
            .reviewerUserId(teamLeader.getUserId());
    if (accepted) {
      review.reasonOfDenial(modelGenerator.generateField(RequestModel::reasonOfDenial));
    }
    //noinspection unchecked
    return (B) review;
  }

  public @Nonnull TeamJoinRequest generateTeamJoinRequest(
      @Nonnull Team team,
      @Nonnull SpaceMember candidate,
      @Nonnull RequestModel requestModel,
      @Nonnull TimeRange timeRange) {
    final ModelGenerator<RequestModel> modelGenerator = ModelGenerator.fromModel(requestModel);
    // create the request
    final TeamJoinRequest teamJoinRequest =
        teamJoinRequestDomainService.createTeamJoinRequest(
            team,
            modelGenerator.generateField(RequestModel::publishingConsent),
            modelGenerator.generateField(RequestModel::message),
            candidate,
            InstantUtils.randomBetween(timeRange));
    requestEventPublisher.publish(teamJoinRequest.extractDomainEvents());
    final RequestStatus requestStatus = modelGenerator.generateField(RequestModel::status);
    // potentially review it
    if (requestStatus.isReviewed()) {
      final boolean accepted = requestStatus == RequestStatus.ACCEPTED;
      teamJoinRequestDomainService.reviewTeamJoinRequest(
          teamJoinRequest,
          team.getLeader().asSpaceMember(),
          accepted,
          accepted ? modelGenerator.generateField(RequestModel::reasonOfDenial) : null,
          InstantUtils.randomAfter(teamJoinRequest.getCreatedAt()));
    } else if (requestStatus == RequestStatus.CANCELED) {
      requestDomainService.cancelRequest(
          teamJoinRequest, InstantUtils.randomAfter(teamJoinRequest.getCreatedAt()));
    }
    requestEventPublisher.publish(teamJoinRequest.extractDomainEvents());
    return teamJoinRequest;
  }
}
