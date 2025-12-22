/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.domain.model.ModelFactory;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.update.Update.TargetType;

public final class RequestFactory extends ModelFactory {

  private RequestFactory() {}

  public static @Nonnull Request initializeJoinTeamRequest(
      @Nonnull Team team, @Nonnull String message, @Nonnull SpaceMember requester) {
    final String teamId = team.getTeamId().asString();
    final RequestId requestId = RequestId.of(randomId());
    return Request.newBuilder(
            requestId, RequestType.JOIN_TEAM, message, requester, TargetType.TEAM, teamId)
        .build();
  }

  public static @Nonnull Request intitializeTeamVerificationRequest(
      @Nonnull Team team, @Nonnull String message, @Nonnull SpaceMember requester) {
    final String teamId = team.getTeamId().asString();
    final RequestId requestId = RequestId.of(randomId());
    return Request.newBuilder(
            requestId, RequestType.TEAM_VERIFICATION, message, requester, TargetType.TEAM, teamId)
        .build();
  }

  public static @Nonnull Request initializeTaskProposalRequest(
      @Nonnull Task task,
      @Nullable Boolean requiredAdvisors,
      @Nonnull String message,
      @Nonnull SpaceMember requester) {
    final String taskId = task.getTaskId().asString();
    final RequestId requestId = RequestId.of(randomId());
    final var request =
        Request.newBuilder(
            requestId, RequestType.TASK_PROPOSAL, message, requester, TargetType.TASK, taskId);

    final RequestRequirement requestRequiresAdvisors;
    if (requiredAdvisors != null) {
      requestRequiresAdvisors = RequestRequirement.REQUIRES_ADVISORS;
      request.requirement(requestRequiresAdvisors);
    }

    return request.build();
  }

  public static @Nonnull Request initializeAssignmentProgressReviewRequest(
      @Nonnull Task task, @Nonnull String message, @Nonnull SpaceMember requester) {
    final String taskId = task.getTaskId().asString();
    final RequestId requestId = RequestId.of(randomId());
    return Request.newBuilder(
            requestId,
            RequestType.ASSIGNMENT_PROGRESS_REVIEW,
            message,
            requester,
            TargetType.REQUEST,
            taskId)
        .build();
  }
}
