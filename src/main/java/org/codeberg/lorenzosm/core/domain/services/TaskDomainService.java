/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskFactory;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskExistsException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;

// FIXME: [Clean Architecture] this should be an adapter to a port.
@Dependent
public class TaskDomainService {

  private final TeamRepository teamRepository;
  private final TaskRepository taskRepository;
  private final SpaceMemberRepository spaceMemberRepository;

  @Inject
  public TaskDomainService(
      @Nonnull TeamRepository teamRepository,
      @Nonnull TaskRepository taskRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository) {
    this.teamRepository = teamRepository;
    this.taskRepository = taskRepository;
    this.spaceMemberRepository = spaceMemberRepository;
  }

  public @Nonnull Task createTask(
      @Nonnull Space space,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      boolean drafted,
      @Nonnull Set<Label> labels,
      @Nonnull SpaceMember creator) {
    if (taskRepository.existsByTitle(title)) {
      throw TaskExistsException.ofTaskTitle(title);
    }
    if (!drafted && creator.getRole() != SpaceRole.ORGANIZER) {
      throw TaskException.ofNonOrganizerCannotCreateNonDraftedTask();
    }
    if (creator.getRole() != SpaceRole.ORGANIZER && creator.getRole() != SpaceRole.CANDIDATE) {
      throw TaskException.ofCreatorMustBeOrganizerOrCandidate(creator.getRole());
    }
    if (!spaceMemberRepository.isMemberOfSpace(creator.getUserId(), space.getSpaceId())) {
      throw TaskException.ofCreatorMustBelongToTaskSpace();
    }

    return TaskFactory.initializeTask(space, title, statement, creator)
        .drafted(drafted)
        .labels(labels)
        .build();
  }

  // TODO: [domain logic] limit the number of advisors that can be assigned
  public void assignTask(
      @Nonnull Task task, @Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    if (task.isDrafted()) {
      final boolean taskCreatorIsTheTeamLeader =
          taskRepository
              .isTaskCreatorLeaderOfTeam(task.getTaskId(), team.getTeamId());
      if (!taskCreatorIsTheTeamLeader) {
        throw AssignmentException.ofDraftedTaskUnassignable();
      }
    }
    if (!team.isVerified()) {
      throw AssignmentException.ofUnverifiedTeamUnassignable();
    }
    if (teamRepository.isTeamAssigned(team.getTeamId())) {
      throw AssignmentException.ofAssignedTeamUnassignable();
    }

    // FIXME: [DDD] writing multiple aggregates (Task & SpaceMember) in the same transaction(!)
    for (SpaceMember advisor : advisors) {
      advisor.increaseAdvisedTasksCount();
    }

    task.assignTo(team, advisors);
  }

  // TODO: updateProgress, grade, publish, ...
}
