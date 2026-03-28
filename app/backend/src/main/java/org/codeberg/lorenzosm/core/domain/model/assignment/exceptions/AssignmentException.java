/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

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

  public static AssignmentException ofTaskAndTeamHaveDifferentSpace() {
    return new AssignmentException(AssignmentError.TASK_AND_TEAM_HAVE_DIFFERENT_SPACE);
  }

  public static AssignmentException ofTaskAndAdvisorsHaveDifferentSpace() {
    return new AssignmentException(AssignmentError.TASK_AND_ADVISORS_HAVE_DIFFERENT_SPACE);
  }

  public static AssignmentException ofAdvisorAlreadyAdded(@Nonnull UserId userId) {
    return new AssignmentException(AssignmentError.ADVISOR_ALREADY_ADDED, userId.asString());
  }

  public static AssignmentException ofAdvisorAssignmentsLimitReached(@Nonnull UserId userId) {
    return new AssignmentException(
        AssignmentError.ADVISOR_ASSIGNMENTS_LIMIT_REACHED, userId.asString());
  }

  public static AssignmentException ofUserIsNotLeaderOfVerifiedAndUnassignedTeam() {
    return new AssignmentException(
        AssignmentError.USER_IS_NOT_LEADER_OF_VERIFIED_AND_UNASSIGNED_TEAM);
  }

  public @Nonnull AssignmentError assignmentError() {
    return assignmentError;
  }

  /** Errors that may occur in the context of an assignment. */
  public enum AssignmentError implements DomainError {
    /** Cannot assign an unverified team to a task. */
    UNVERIFIED_TEAM_UNASSIGNABLE("assignment.unverified_team.unassignable"),

    /** Cannot assign a drafted task to a team if not created by the team's leader. */
    DRAFTED_TASK_UNASSIGNABLE("assignment.drafted_task.unassignable"),

    /** An assigned team cannot be assigned to another task. */
    ASSIGNED_TEAM_UNASSIGNABLE("assignment.assigned_team.unassignable"),

    /** An assigned task cannot be assigned to another team. */
    ASSIGNED_TASK_UNASSIGNABLE("assignment.assigned_task.unassignable"),

    /** An attempt was made to modify an assignment that has ended. */
    ENDED_ASSIGNMENT_UNMODIFIABLE("assignment.ended.unmodifiable"),

    /** An attempt was made to publish an active assignment. */
    ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE("assignment.active.not_publishable"),

    /** The score for the assignment is not the maximum value, yet has honors. */
    SCORE_NON_MAX_WITH_HONORS("assignment.score.not_max_with_honors"),

    /** The task and assigned team don't belong to the same space. */
    TASK_AND_TEAM_HAVE_DIFFERENT_SPACE("assignment.task_and_team_have_different_space"),

    /** The task and one or more advisors don't belong to the same space. */
    TASK_AND_ADVISORS_HAVE_DIFFERENT_SPACE("assignment.task_and_advisors_have_different_space"),

    /** The advisor is already added to the assignment. */
    ADVISOR_ALREADY_ADDED("assignment.advisor_already_added"),

    /** The advisor cannot advise on anymore assignments, as their limit has been reached. */
    ADVISOR_ASSIGNMENTS_LIMIT_REACHED("assignment.advisor_assignments_limit_reached"),

    /** The user is not a leader of a verified and unassigned team in the same space of the task. */
    USER_IS_NOT_LEADER_OF_VERIFIED_AND_UNASSIGNED_TEAM(
        "assignment.user_is_not_leader_of_verified_and_unassigned_team");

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
