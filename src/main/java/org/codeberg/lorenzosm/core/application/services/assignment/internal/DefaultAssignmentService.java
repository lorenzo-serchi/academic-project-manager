/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.assignment.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.mappers.AssignmentMapper;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.services.AssignmentDomainService;

@Dependent
public class DefaultAssignmentService extends AbstractApplicationService<Assignment>
    implements AssignmentService {

  private final TeamRepository teamRepository;
  private final TaskRepository taskRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final UserRepository userRepository;
  private final AssignmentRepository assignmentRepository;
  private final AssignmentDomainService assignmentService;
  private final AssignmentEventPublisher eventPublisher;
  private final AssignmentMapper assignmentMapper;

  @Inject
  public DefaultAssignmentService(
      @Nonnull TeamRepository teamRepository,
      @Nonnull TaskRepository taskRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentQueryRepository assignmentQueryRepository,
      @Nonnull AssignmentDomainService assignmentService,
      @Nonnull AssignmentEventPublisher eventPublisher,
      @Nonnull AssignmentMapper assignmentMapper) {
    super(assignmentQueryRepository);
    this.spaceMemberRepository = spaceMemberRepository;
    this.userRepository = userRepository;
    this.assignmentRepository = assignmentRepository;
    this.assignmentService = assignmentService;
    this.assignmentMapper = assignmentMapper;
    this.eventPublisher = eventPublisher;
  }

  // FIXME: [performance] look for an acceptable way to reduce the number of queries
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull AssignmentDto assignTask(@Nonnull AssignTaskCommand assignCommand) {
    // fetch the task
    final Task task =
        taskRepository
            .findById(assignCommand.taskId(), Task.LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new TaskNotFoundException(assignCommand.taskId()));

    // fetch the team
    final Team team =
        teamRepository
            .findById(assignCommand.teamId(), Team.LoadStrategy.LOAD_WITH_SPACE_AND_MEMBERS)
            .orElseThrow(() -> new TeamNotFoundException(assignCommand.teamId()));

    // fetch the advisors
    final Set<UserId> advisorUserIds = assignCommand.advisorUserIds();
    final Set<SpaceMember> advisors =
        spaceMemberRepository.findByUserIdsInSpaceOfTask(
            advisorUserIds, task.getTaskId(), LoadStrategy.LOAD_WITH_USER_AND_SPACE);
    if (advisorUserIds.size() != advisors.size()) {
      // TODO: give feedback on which advisor was not found
      // TODO: use a specific SpaceMemberNotFoundError (e.g. for advisors/candidates/organizer)
      throw new SpaceMemberNotFoundException();
    }

    // create the assignment
    final Assignment assignment = assignmentService.assignTask(task, team, advisors);

    assignmentRepository.add(assignment);

    // publish events
    eventPublisher.publish(assignment.extractDomainEvents());

    // these are already loaded
    final Space space = task.getSpace();
    final Set<User> advisorUsers =
        advisors.stream().map(SpaceMember::getUser).collect(Collectors.toSet());

    // load the team member users with another query (avoid cartesian explosion)
    final Set<UserId> teamMemberUserIds =
        team.getMembers().stream().map(TeamMember::getUserId).collect(Collectors.toSet());
    final Set<User> teamMemberUsers =
        userRepository.findByIds(teamMemberUserIds, NoLoadStrategy.instance());

    return assignmentMapper.toAppDto(
        assignment, space.getSpaceId(), team, advisors, advisorUsers, team.getMembers(), teamMemberUsers);
  }
}
