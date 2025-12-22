/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class AssignmentException extends DomainException {

  @Serial private static final long serialVersionUID = 4355540252949076305L;

  private final AssignmentError assignmentError;

  private AssignmentException(@Nonnull AssignmentError assignmentError, Serializable... args) {
    super(assignmentError, args);
    this.assignmentError = assignmentError;
  }

  public static AssignmentException ofUnverifiedTeamUnassignable() {
    return new AssignmentException(AssignmentError.UNVERIFIED_TEAM_UNASSIGNABLE);
  }

  public static AssignmentException ofDraftedTaskUnassignable() {
    return new AssignmentException(AssignmentError.DRAFTED_TASK_UNASSIGNABLE);
  }

  public static AssignmentException ofAssignedTeamUnassignable() {
    return new AssignmentException(AssignmentError.ASSIGNED_TEAM_UNASSIGNABLE);
  }

  public static AssignmentException ofAssignedTaskUnassignable() {
    return new AssignmentException(AssignmentError.ASSIGNED_TASK_UNASSIGNABLE);
  }

  public static AssignmentException ofEndedAssignmentUnmodifiable() {
    return new AssignmentException(AssignmentError.ENDED_ASSIGNMENT_UNMODIFIABLE);
  }

  public static AssignmentException ofActiveAssignmentNotPublishable() {
    return new AssignmentException(AssignmentError.ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE);
  }

  public static AssignmentException ofScoreNonMaxWithHonors() {
    return new AssignmentException(AssignmentError.SCORE_NON_MAX_WITH_HONORS);
  }

  public @Nonnull AssignmentError assignmentError() {
    return assignmentError;
  }

  /** Errors that may occur in the context of an assignment. */
  public enum AssignmentError implements DomainError {
    /** Cannot assign an unverified team to a task. */
    UNVERIFIED_TEAM_UNASSIGNABLE("task.assignment.unverified_team.unassignable"),

    /** Cannot assign a drafted task to a team if not created by the team's leader. */
    DRAFTED_TASK_UNASSIGNABLE("task.assignment.drafted_task.unassignable"),

    /** An assigned team cannot be assigned to another task. */
    ASSIGNED_TEAM_UNASSIGNABLE("task.assignment.assigned_team.unassignable"),

    /** An assigned task cannot be assigned to another team. */
    ASSIGNED_TASK_UNASSIGNABLE("task.assignment.assigned_task.unassignable"),

    /** An attempt was made to modify an assignment that has ended. */
    ENDED_ASSIGNMENT_UNMODIFIABLE("task.assignment.ended.unmodifiable"),

    /** An attempt was made to publish an active assignment. */
    ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE("task.assignment.active.not_publishable"),

    /** The score for the assignment is not the maximum value, yet has honors. */
    SCORE_NON_MAX_WITH_HONORS("task.assignment.score.not_max_with_honors");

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
