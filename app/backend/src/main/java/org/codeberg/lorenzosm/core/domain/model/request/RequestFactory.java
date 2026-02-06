/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class RequestFactory extends DomainModelFactory {

  private RequestFactory() {}

  public static @Nonnull AssignmentProgressReviewRequest initializeAssignmentProgressReviewRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull AssignmentId assignmentId) {
    return AssignmentProgressReviewRequest.of(
        RequestId.of(randomId()), space, message, requester, assignmentId);
  }

  public static @Nonnull TeamJoinRequest initializeTeamJoinRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      boolean publishingConsent) {
    return TeamJoinRequest.of(
        RequestId.of(randomId()), space, message, requester, teamId, publishingConsent);
  }

  public static @Nonnull TaskAssignmentRequest initializeTaskAssignmentRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle taskTitle) {
    return TaskAssignmentRequest.of(
        RequestId.of(randomId()), space, message, requester, teamId, taskId, taskTitle);
  }

  public static @Nonnull TeamVerificationRequest initializeTeamVerificationRequest(
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId) {
    return TeamVerificationRequest.of(RequestId.of(randomId()), space, message, requester, teamId);
  }
}
