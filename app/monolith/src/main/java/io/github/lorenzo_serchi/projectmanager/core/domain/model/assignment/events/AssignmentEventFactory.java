/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class AssignmentEventFactory extends DomainEventFactory {

  private AssignmentEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull AdvisorAdded advisorAdded(
      @Nonnull Assignment assignment, @Nonnull SpaceMember advisor, @Nonnull Instant timestamp) {
    return new AdvisorAdded(
        randomId(), timestamp, assignment.getAssignmentId(), advisor.getUserId());
  }

  public static @Nonnull AdvisorRemoved advisorRemoved(
      @Nonnull Assignment assignment, @Nonnull SpaceMember advisor, @Nonnull Instant timestamp) {
    return new AdvisorRemoved(
        randomId(), timestamp, assignment.getAssignmentId(), advisor.getUserId());
  }

  public static @Nonnull AssignmentEnded assignmentEnded(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentEnded(
        randomId(), timestamp, assignment.getAssignmentId(), assignment.getScoreNonNull());
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * task}, {@code team}, and its {@code advisories} (and its {@code advisor}).
   */
  public static @Nonnull AssignmentCreated assignmentCreated(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentCreated(
        randomId(),
        timestamp,
        assignment.getAssignmentId(),
        assignment.getTask().getTaskId(),
        assignment.getTask().getTitle(),
        assignment.getTeam().getTeamId(),
        assignment.getAdvisors().stream().map(SpaceMember::getUserId).collect(Collectors.toSet()));
  }

  public static @Nonnull AssignmentProgressChanged assignmentProgressChanged(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentProgressChanged(
        randomId(), timestamp, assignment.getAssignmentId(), assignment.getProgress());
  }

  public static @Nonnull AssignmentScoreChanged assignmentScoreChanged(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentScoreChanged(
        randomId(), timestamp, assignment.getAssignmentId(), assignment.getScoreNonNull());
  }

  public static @Nonnull AssignmentPublishedStatusChanged assignmentPublishedStatusChanged(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentPublishedStatusChanged(
        randomId(), timestamp, assignment.getAssignmentId(), assignment.isPublished());
  }

  public static @Nonnull AssignmentTombstoned assignmentTombstoned(
      @Nonnull Assignment assignment, @Nonnull Instant timestamp) {
    return new AssignmentTombstoned(
        randomId(), timestamp, assignment.getAssignmentId(), assignment.getStatus());
  }
}
