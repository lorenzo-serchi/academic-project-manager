/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal.request.strategy;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationException;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.AssignmentProgressReviewRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TaskAssignmentRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TeamJoinRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TeamVerificationRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.ReviewAssignmentProgressRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TaskAssignmentRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TeamJoinRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TeamVerificationRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@ApplicationScoped
public class RequestHandler {

  public @Nonnull Request createRequest(@Nonnull RequestCreationCmd creationCmd) {
    return switch (creationCmd) {
      case AssignmentProgressReviewRequestCreationCmd assignmentProgressReviewRequestCreationCmd ->
          CDI.current()
              .select(AssignmentProgressReviewRequestStrat.class)
              .get()
              .createRequest(assignmentProgressReviewRequestCreationCmd);
      case TaskAssignmentRequestCreationCmd createTaskAssignmentRequestCmd ->
          CDI.current()
              .select(TaskAssignmentRequestStrat.class)
              .get()
              .createRequest(createTaskAssignmentRequestCmd);
      case TeamJoinRequestCreationCmd createTeamJoinRequestCmd ->
          CDI.current()
              .select(TeamJoinRequestStrat.class)
              .get()
              .createRequest(createTeamJoinRequestCmd);
      case TeamVerificationRequestCreationCmd createTeamVerificationRequestCmd ->
          CDI.current()
              .select(TeamVerificationRequestStrat.class)
              .get()
              .createRequest(createTeamVerificationRequestCmd);
    };
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <p>If the {@code request} is an {@link AssignmentProgressReviewRequest}, then:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, {@code requester}, and
   *       its {@code assignment}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   *
   * <p>if it is a {@link TaskAssignmentRequest}, then:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, its {@code requester},
   *       its {@code task} (and its {@code space}), and its {@code team} (and its {@code space}).
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   *
   * <p>if it is a {@link TeamJoinRequest}, then {@code request} is expected to be loaded with its
   * {@code requester} and {@code team}.
   *
   * <p>if it is a {@link TeamVerificationRequest}, then:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, {@code requester}, and
   *       its {@code team}.
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public void reviewRequest(
      @Nonnull Request request,
      @Nonnull SpaceMember reviewer,
      @Nonnull RequestReviewCmd reviewCmd) {
    switch (reviewCmd) {
      case ReviewAssignmentProgressRequestReviewCmd reviewAssignmentProgressReviewRequestCmd -> {
        if (request instanceof AssignmentProgressReviewRequest assignmentProgressReviewRequest) {
          CDI.current()
              .select(AssignmentProgressReviewRequestStrat.class)
              .get()
              .reviewRequest(
                  assignmentProgressReviewRequest,
                  reviewer,
                  reviewAssignmentProgressReviewRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case TaskAssignmentRequestReviewCmd reviewTaskAssignmentRequestCmd -> {
        if (request instanceof TaskAssignmentRequest taskAssignmentRequest) {
          CDI.current()
              .select(TaskAssignmentRequestStrat.class)
              .get()
              .reviewRequest(taskAssignmentRequest, reviewer, reviewTaskAssignmentRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case TeamJoinRequestReviewCmd reviewTeamJoinRequestCmd -> {
        if (request instanceof TeamJoinRequest teamJoinRequest) {
          CDI.current()
              .select(TeamJoinRequestStrat.class)
              .get()
              .reviewRequest(teamJoinRequest, reviewer, reviewTeamJoinRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case TeamVerificationRequestReviewCmd reviewTeamVerificationRequestCmd -> {
        if (request instanceof TeamVerificationRequest teamVerificationRequest) {
          CDI.current()
              .select(TeamVerificationRequestStrat.class)
              .get()
              .reviewRequest(teamVerificationRequest, reviewer, reviewTeamVerificationRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
    }
  }
}
