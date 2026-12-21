/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class AssignmentException extends DomainException {

  private AssignmentException(@Nonnull AssignmentError assignmentError, Serializable... args) {
    super(assignmentError, args);
  }

  public static @Nonnull AssignmentException ofNotFound(@Nonnull AssignmentIdExt assignmentId) {
    return new AssignmentException(AssignmentError.NOT_FOUND, assignmentId.toString());
  }

  public static @Nonnull AssignmentException ofNotFound(@Nonnull String assignmentIdString) {
    return new AssignmentException(AssignmentError.NOT_FOUND, assignmentIdString);
  }

  public static @Nonnull AssignmentException ofAlreadyTombstoned() {
    return new AssignmentException(AssignmentError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull AssignmentException ofAlreadyActive() {
    return new AssignmentException(AssignmentError.ALREADY_ACTIVE);
  }

  public static @Nonnull AssignmentException ofAlreadyPublished() {
    return new AssignmentException(AssignmentError.ALREADY_PUBLISHED);
  }

  public static @Nonnull AssignmentException ofInvalidStateTransition() {
    return new AssignmentException(AssignmentError.INVALID_STATE_TRANSITION);
  }

  public static @Nonnull AssignmentException ofAlreadyArchived() {
    return new AssignmentException(AssignmentError.ALREADY_ARCHIVED);
  }

  public static @Nonnull AssignmentException ofActiveNotPublishable() {
    return new AssignmentException(AssignmentError.ACTIVE_NOT_PUBLISHABLE);
  }

  public static @Nonnull AssignmentException ofCannotChangeProgressOfArchivedAssignment() {
    return new AssignmentException(AssignmentError.ARCHIVED_PROGRESS_NOT_CHANGEABLE);
  }

  public static @Nonnull AssignmentException ofCannotChangeAdvisorsOfArchivedAssignment() {
    return new AssignmentException(AssignmentError.ARCHIVED_ADVISORS_NOT_CHANGEABLE);
  }

  public static @Nonnull AssignmentException ofScoreNonMaxWithHonors() {
    return new AssignmentException(AssignmentError.SCORE_NON_MAX_WITH_HONORS);
  }

  public static @Nonnull AssignmentException ofAssignmentAndAdvisorHaveDifferentSpace() {
    return new AssignmentException(AssignmentError.ASSIGNMENT_ADVISOR_DIFFERENT_SPACE);
  }

  public static @Nonnull AssignmentException ofTaskAndAdvisorHaveDifferentSpace() {
    return new AssignmentException(AssignmentError.TASK_ADVISOR_DIFFERENT_SPACE);
  }

  public static @Nonnull AssignmentException ofTaskAndTeamHaveDifferentSpace() {
    return new AssignmentException(AssignmentError.TASK_TEAM_DIFFERENT_SPACE);
  }

  public static @Nonnull AssignmentException ofAdvisorAlreadyAdded() {
    return new AssignmentException(AssignmentError.ADVISOR_ALREADY_ADVISING);
  }

  public static @Nonnull AssignmentException ofAdvisorsLimitReached(int limit) {
    return new AssignmentException(AssignmentError.ADVISORS_LIMIT_REACHED, limit);
  }

  /** Errors that may occur in the context of an assignment. */
  public enum AssignmentError implements DomainError {
    /** The assignment could not be found. */
    NOT_FOUND("assignment.not_found"),

    /** The assignment has already been tombstoned. */
    ALREADY_TOMBSTONED("assignment.already_tombstoned"),

    /** The assignment is already active. */
    ALREADY_ACTIVE("assignment.already_active"),

    /** The assignment is already published. */
    ALREADY_PUBLISHED("assignment.already_published"),

    /** Invalid assignment state transition. */
    INVALID_STATE_TRANSITION("assignment.invalid_state_transition"),

    /** The assignment is already archived. */
    ALREADY_ARCHIVED("assignment.already_archived"),

    /** Cannot publish an active assignment. */
    ACTIVE_NOT_PUBLISHABLE("assignment.active.not_publishable"),

    /** Cannot change the progress of an archived assignment. */
    ARCHIVED_PROGRESS_NOT_CHANGEABLE("assignment.archived.progress_not_changeable"),

    /** Cannot change the advisors of an archived assignment. */
    ARCHIVED_ADVISORS_NOT_CHANGEABLE("assignment.archived.advisors_not_changeable"),

    /** The score for the assignment is not the maximum value, yet has honors. */
    SCORE_NON_MAX_WITH_HONORS("assignment.score_not_max_with_honors"),

    /** Assignment and advisors do not belong to the same space. */
    ASSIGNMENT_ADVISOR_DIFFERENT_SPACE("assignment.assignment_and_advisor_have_different_space"),

    /** The task and one or more advisors do not belong to the same space. */
    TASK_ADVISOR_DIFFERENT_SPACE("assignment.task_and_advisors_have_different_space"),

    /** Task and team do not belong to the same space. */
    TASK_TEAM_DIFFERENT_SPACE("assignment.task_and_team_have_different_space"),

    /** The advisor is already advising the assignment. */
    ADVISOR_ALREADY_ADVISING("assignment.advisor_already_advising"),

    /** The maximum number of advisors for an assignment has been reached. */
    ADVISORS_LIMIT_REACHED("assignment.advisors_limit_reached");

    private final String errorId;

    AssignmentError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
