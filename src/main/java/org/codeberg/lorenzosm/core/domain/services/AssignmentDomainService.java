/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;

@Dependent
public class AssignmentDomainService {

  private final TeamRepository teamRepository;
  private final TaskRepository taskRepository;

  public AssignmentDomainService(
      @Nonnull TeamRepository teamRepository, @Nonnull TaskRepository taskRepository) {
    this.teamRepository = teamRepository;
    this.taskRepository = taskRepository;
  }

  // TODO: [domain logic] limit the number of advisors that can be assigned
  public Assignment assignTask(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    if(!task.getSpace().equals(team.getSpace())){
      throw AssignmentException.ofTaskAndTeamHaveDifferentSpace();
    }
    if(advisors.stream().map(SpaceMember::getSpace).anyMatch(space -> !task.getSpace().equals(space))){
      throw AssignmentException.ofTaskAndAdvisorsHaveDifferentSpace();
    }
    if (!team.isVerified()) {
      throw AssignmentException.ofUnverifiedTeamUnassignable();
    }
    if (task.isDrafted()) {
      final boolean taskCreatorIsTheTeamLeader =
          taskRepository
              .isTaskCreatorLeaderOfTeam(task.getTaskId(), team.getTeamId());
      if (!taskCreatorIsTheTeamLeader) {
        throw AssignmentException.ofDraftedTaskUnassignable();
      }
    }
    if (teamRepository.isTeamAssigned(team.getTeamId())) {
      throw AssignmentException.ofAssignedTeamUnassignable();
    }

    final Assignment assignment = AssignmentFactory.initializeAssignment(task, team, advisors);

    // FIXME: [DDD] writing multiple aggregates (SpaceMember & Task) in the same transaction(!)
    for (SpaceMember advisor : advisors) {
      advisor.increaseAdvisedTasksCount();
    }
    task.setAssignment(assignment);

    return assignment;
  }

  // TODO: updateProgress, grade, publish, ...
}
