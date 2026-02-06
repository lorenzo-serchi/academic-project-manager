/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.strategy;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.spi.CDI;
import org.codeberg.lorenzosm.common.application.exceptions.ApplicationException;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTeamVerificationRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTeamJoinRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTeamVerificationRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class RequestHandler {

  public @Nonnull RequestDto createRequest(@Nonnull CreateRequestCmd cmd) {
    return switch (cmd) {
      case CreateAssignmentProgressReviewRequestCmd createAssignmentProgressReviewRequestCmd ->
          CDI.current()
              .select(AssignmentProgressReviewRequestStrat.class)
              .get()
              .createRequest(createAssignmentProgressReviewRequestCmd);
      case CreateTaskAssignmentRequestCmd createTaskAssignmentRequestCmd ->
          CDI.current()
              .select(TaskAssignmentRequestStrat.class)
              .get()
              .createRequest(createTaskAssignmentRequestCmd);
      case CreateTeamJoinRequestCmd createTeamJoinRequestCmd ->
          CDI.current()
              .select(TeamJoinRequestStrat.class)
              .get()
              .createRequest(createTeamJoinRequestCmd);
      case CreateTeamVerificationRequestCmd createTeamVerificationRequestCmd ->
          CDI.current()
              .select(TeamVerificationRequestStrat.class)
              .get()
              .createRequest(createTeamVerificationRequestCmd);
    };
  }

  @Nonnull
  public RequestDto reviewRequest(
      @Nonnull Request request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull ReviewRequestCmd reviewCmd) {
    return switch (reviewCmd) {
      case ReviewAssignmentProgressReviewRequestCmd reviewAssignmentProgressReviewRequestCmd -> {
        if (request instanceof AssignmentProgressReviewRequest assignmentProgressReviewRequest) {
          yield CDI.current()
              .select(AssignmentProgressReviewRequestStrat.class)
              .get()
              .reviewRequest(
                  assignmentProgressReviewRequest,
                  spaceId,
                  requesterUser,
                  reviewer,
                  reviewerUser,
                  reviewAssignmentProgressReviewRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case ReviewTaskAssignmentRequestCmd reviewTaskAssignmentRequestCmd -> {
        if (request instanceof TaskAssignmentRequest taskAssignmentRequest) {
          yield CDI.current()
              .select(TaskAssignmentRequestStrat.class)
              .get()
              .reviewRequest(
                  taskAssignmentRequest,
                  spaceId,
                  requesterUser,
                  reviewer,
                  reviewerUser,
                  reviewTaskAssignmentRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case ReviewTeamJoinRequestCmd reviewTeamJoinRequestCmd -> {
        if (request instanceof TeamJoinRequest teamJoinRequest) {
          yield CDI.current()
              .select(TeamJoinRequestStrat.class)
              .get()
              .reviewRequest(
                  teamJoinRequest,
                  spaceId,
                  requesterUser,
                  reviewer,
                  reviewerUser,
                  reviewTeamJoinRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
      case ReviewTeamVerificationRequestCmd reviewTeamVerificationRequestCmd -> {
        if (request instanceof TeamVerificationRequest teamVerificationRequest) {
          yield CDI.current()
              .select(TeamVerificationRequestStrat.class)
              .get()
              .reviewRequest(
                  teamVerificationRequest,
                  spaceId,
                  requesterUser,
                  reviewer,
                  reviewerUser,
                  reviewTeamVerificationRequestCmd);
        } else {
          throw ApplicationException.ofMismatchedRequestReviewType();
        }
      }
    };
  }
}
