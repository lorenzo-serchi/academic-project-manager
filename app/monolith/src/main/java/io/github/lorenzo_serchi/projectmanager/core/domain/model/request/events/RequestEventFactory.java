/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;

public final class RequestEventFactory extends DomainEventFactory {

  private RequestEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester}.
   */
  public static @Nonnull RequestAccepted requestAccepted(
      @Nonnull Request request, @Nonnull Instant timestamp) {
    return new RequestAccepted(
        randomId(),
        timestamp,
        request.getRequestId(),
        request.getRequester().getUserId(),
        request.getType());
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester}.
   */
  public static @Nonnull RequestDenied requestDenied(
      @Nonnull Request request, @Nonnull Instant timestamp) {
    return new RequestDenied(
        randomId(),
        timestamp,
        request.getRequestId(),
        request.getRequester().getUserId(),
        request.getType(),
        request.getReasonOfDenial());
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * requester}.
   */
  public static @Nonnull RequestCancelled requestCancelled(
      @Nonnull Request request, @Nonnull Instant timestamp) {
    return new RequestCancelled(
        randomId(),
        timestamp,
        request.getRequestId(),
        request.getRequester().getUserId(),
        request.getType());
  }

  /**
   * <strong>Performance note</strong>: {@code assignmentProgressReviewRequest} is expected to be
   * loaded with its {@code space}, {@code requester}, and {@code assignment}.
   */
  public static @Nonnull AssignmentProgressReviewRequested assignmentProgressReviewRequested(
      @Nonnull AssignmentProgressReviewRequest assignmentProgressReviewRequest,
      @Nonnull Instant timestamp) {
    return new AssignmentProgressReviewRequested(
        randomId(),
        timestamp,
        assignmentProgressReviewRequest.getRequestId(),
        assignmentProgressReviewRequest.getSpace().getSpaceId(),
        assignmentProgressReviewRequest.getSpace().getName(),
        assignmentProgressReviewRequest.getMessage(),
        assignmentProgressReviewRequest.getRequester().getUserId(),
        assignmentProgressReviewRequest.getAssignment().getAssignmentId());
  }

  /**
   * <strong>Performance note</strong>: {@code teamJoinRequest} is expected to be loaded with its
   * {@code space}, {@code requester}, and {@code team}.
   */
  public static @Nonnull TeamJoinRequested teamJoinRequested(
      @Nonnull TeamJoinRequest teamJoinRequest, @Nonnull Instant timestamp) {
    return new TeamJoinRequested(
        randomId(),
        timestamp,
        teamJoinRequest.getRequestId(),
        teamJoinRequest.getSpace().getSpaceId(),
        teamJoinRequest.getSpace().getName(),
        teamJoinRequest.getMessage(),
        teamJoinRequest.getRequester().getUserId(),
        teamJoinRequest.getTeam().getTeamId(),
        teamJoinRequest.getPublishingConsent());
  }

  /**
   * <strong>Performance note</strong>: {@code taskAssignmentRequest} is expected to be loaded with
   * its {@code space}, {@code requester}, {@code team}, and {@code task}.
   */
  public static @Nonnull TaskAssignmentRequested taskAssignmentRequested(
      @Nonnull TaskAssignmentRequest taskAssignmentRequest, @Nonnull Instant timestamp) {
    return new TaskAssignmentRequested(
        randomId(),
        timestamp,
        taskAssignmentRequest.getRequestId(),
        taskAssignmentRequest.getSpace().getSpaceId(),
        taskAssignmentRequest.getSpace().getName(),
        taskAssignmentRequest.getMessage(),
        taskAssignmentRequest.getRequester().getUserId(),
        taskAssignmentRequest.getTeam().getTeamId(),
        taskAssignmentRequest.getTask().getTaskId(),
        taskAssignmentRequest.getTask().getTitle());
  }

  /**
   * <strong>Performance note</strong>: {@code teamVerificationRequest} is expected to be loaded
   * with its {@code space}, {@code requester}, and {@code team}.
   */
  public static @Nonnull TeamVerificationRequested teamVerificationRequested(
      @Nonnull TeamVerificationRequest teamVerificationRequest, @Nonnull Instant timestamp) {
    return new TeamVerificationRequested(
        randomId(),
        timestamp,
        teamVerificationRequest.getRequestId(),
        teamVerificationRequest.getSpace().getSpaceId(),
        teamVerificationRequest.getSpace().getName(),
        teamVerificationRequest.getMessage(),
        teamVerificationRequest.getRequester().getUserId(),
        teamVerificationRequest.getTeam().getTeamId());
  }
}
