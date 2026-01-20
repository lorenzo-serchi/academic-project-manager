/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class RequestEventFactory extends DomainEventFactory {

  private RequestEventFactory() {}

  public static @Nonnull RequestAccepted requestAccepted(
      @Nonnull RequestId requestId, @Nonnull UserId requesterUserId) {
    return new RequestAccepted(randomId(), Instant.now(), requestId, requesterUserId);
  }

  public static @Nonnull RequestDenied requestDenied(
      @Nonnull RequestId requestId,
      @Nonnull UserId requesterUserId,
      @Nonnull RequestMessage reasonOfDenial) {
    return new RequestDenied(randomId(), Instant.now(), requestId, requesterUserId, reasonOfDenial);
  }

  public static @Nonnull RequestCancelled requestCancelled(
      @Nonnull RequestId requestId, @Nonnull UserId requesterUserId) {
    return new RequestCancelled(randomId(), Instant.now(), requestId, requesterUserId);
  }

  public static @Nonnull AssignmentProgressReviewRequested assignmentProgressReviewRequested(
      @Nonnull RequestId requestId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull AssignmentId assignmentId) {
    return new AssignmentProgressReviewRequested(
        randomId(),
        Instant.now(),
        requestId,
        spaceId,
        spaceName,
        message,
        requesterUserId,
        assignmentId);
  }

  public static @Nonnull TeamJoinRequested teamJoinRequested(
      @Nonnull RequestId requestId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId,
      boolean publishingConsent) {
    return new TeamJoinRequested(
        randomId(),
        Instant.now(),
        requestId,
        spaceId,
        spaceName,
        message,
        requesterUserId,
        teamId,
        publishingConsent);
  }

  public static @Nonnull TaskAssignmentRequested taskAssignmentRequested(
      @Nonnull RequestId requestId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle taskTitle) {
    return new TaskAssignmentRequested(
        randomId(),
        Instant.now(),
        requestId,
        spaceId,
        spaceName,
        message,
        requesterUserId,
        teamId,
        taskId,
        taskTitle);
  }

  public static @Nonnull TeamVerificationRequested teamVerificationRequested(
      @Nonnull RequestId requestId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId) {
    return new TeamVerificationRequested(
        randomId(), Instant.now(), requestId, spaceId, spaceName, message, requesterUserId, teamId);
  }
}
