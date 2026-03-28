/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class AssignmentDomainService {

  private final TeamRepository teamRepository;
  private final TaskRepository taskRepository;

  public AssignmentDomainService(
      @Nonnull TeamRepository teamRepository, @Nonnull TaskRepository taskRepository) {
    this.teamRepository = teamRepository;
    this.taskRepository = taskRepository;
  }

  public @Nonnull Assignment assignTask(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    assertAssignabilityCondition(task, team, advisors);

    final Assignment assignment =
        AssignmentFactory.initializeAssignment(task.getSpace().getSpaceId(), task, team, advisors);

    // FIXME: [DDD] writing multiple aggregates (SpaceMember & Task) in the same transaction(!)
    for (SpaceMember advisor : advisors) {
      advisor.increaseAdvisedTasksCount();
    }
    task.setAssignment(assignment);

    return assignment;
  }

  private void assertAssignabilityCondition(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    if (!task.getSpace().equals(team.getSpace())) {
      throw AssignmentException.ofTaskAndTeamHaveDifferentSpace();
    }
    if (advisors.stream()
        .map(SpaceMember::getSpace)
        .anyMatch(space -> !task.getSpace().equals(space))) {
      throw AssignmentException.ofTaskAndAdvisorsHaveDifferentSpace();
    }
    final Optional<SpaceMember> advisorThatCannotAdvise =
        advisors.stream().filter(advisor -> !advisor.canAdvise()).findFirst();
    if (advisorThatCannotAdvise.isPresent()) {
      throw AssignmentException.ofAdvisorAssignmentsLimitReached(
          advisorThatCannotAdvise.get().getUserId());
    }
    assertTaskIsAssignable(task);
    if (!team.isVerified()) {
      throw AssignmentException.ofUnverifiedTeamUnassignable();
    }
    if (task.isDrafted()) {
      final boolean taskCreatorIsTheTeamLeader =
          taskRepository.isTaskCreatorLeaderOfTeam(task.getTaskId(), team.getTeamId());
      if (!taskCreatorIsTheTeamLeader) {
        throw AssignmentException.ofDraftedTaskUnassignable();
      }
    }
    if (teamRepository.isTeamAssigned(team.getTeamId())) {
      throw AssignmentException.ofAssignedTeamUnassignable();
    }
  }

  private void assertAssignabilityCondition(@Nonnull Task task, @Nonnull UserId userId) {
    assertTaskIsAssignable(task);
    if (task.isDrafted() && !task.getCreatorUserId().equals(userId)) {
      throw AssignmentException.ofDraftedTaskUnassignable();
    }
    if (!teamRepository.isUserLeaderOfVerifiedAndUnassignedTeam(
        task.getSpace().getSpaceId(), userId)) {
      throw AssignmentException.ofUserIsNotLeaderOfVerifiedAndUnassignedTeam();
    }
  }

  private void assertTaskIsAssignable(@Nonnull Task task) {
    if (task.isAssigned()) {
      throw AssignmentException.ofAssignedTaskUnassignable();
    }
  }

  public void assertAssignability(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> spaceMembers) {
    assertAssignabilityCondition(task, team, spaceMembers);
  }

  /**
   * Usage note: the task should be loaded eagerly alongside its space (its spaceId is required).
   */
  public void assertAssignability(@Nonnull Task task, @Nonnull UserId userId) {
    assertAssignabilityCondition(task, userId);
  }

  // TODO: updateProgress, grade, publish, ...
}
