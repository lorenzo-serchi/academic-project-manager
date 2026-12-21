/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

public final class RequestFactory extends DomainModelFactory {

  private RequestFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull AssignmentProgressReviewRequest initializeAssignmentProgressReviewRequest(
      @Nonnull Assignment assignment,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    return AssignmentProgressReviewRequest.of(
        RequestIdExt.of(randomId()), message, requester, assignment, now);
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull TeamJoinRequest initializeTeamJoinRequest(
      @Nonnull Team team,
      boolean publishingConsent,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    return TeamJoinRequest.of(
        RequestIdExt.of(randomId()), message, requester, team, publishingConsent, now);
  }

  /**
   * <strong>Performance note</strong>: {@code task} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull TaskAssignmentRequest initializeTaskAssignmentRequest(
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    return TaskAssignmentRequest.of(
        RequestIdExt.of(randomId()), message, requester, task, team, now);
  }

  /**
   * <strong>Performance note</strong>: the {@code team} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull TeamVerificationRequest initializeTeamVerificationRequest(
      @Nonnull Team team,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    return TeamVerificationRequest.of(RequestIdExt.of(randomId()), message, requester, team, now);
  }
}
