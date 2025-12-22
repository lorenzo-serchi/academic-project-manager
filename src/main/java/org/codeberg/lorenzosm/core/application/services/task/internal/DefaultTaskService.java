/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.AssignmentMapper;
import org.codeberg.lorenzosm.core.application.mappers.TaskMapper;
import org.codeberg.lorenzosm.core.application.services.task.TaskService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.Task.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.services.TaskDomainService;

@Dependent
public class DefaultTaskService implements TaskService {

  private final TeamRepository teamRepository;
  private final LabelRepository labelRepository;
  private final SpaceRepository spaceRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final UserRepository userRepository;
  private final TaskDomainService taskDomainService;
  private final TaskRepository taskRepository;
  private final TaskQueryRepository taskQueryRepository;
  private final TaskMapper taskMapper;
  private final AssignmentMapper assignmentMapper;
  private final TaskEventPublisher eventPublisher;

  // FIXME: although the job of application services IS to orchestrate, this is too many
  // parameters (!).
  @Inject
  public DefaultTaskService(
      @Nonnull TeamRepository teamRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TaskRepository taskRepository,
      @Nonnull TaskQueryRepository taskQueryRepository,
      @Nonnull TaskMapper taskMapper,
      @Nonnull AssignmentMapper assignmentMapper,
      @Nonnull TaskEventPublisher eventPublisher) {
    this.teamRepository = teamRepository;
    this.labelRepository = labelRepository;
    this.spaceRepository = spaceRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.userRepository = userRepository;
    this.taskDomainService = taskDomainService;
    this.taskRepository = taskRepository;
    this.taskQueryRepository = taskQueryRepository;
    this.taskMapper = taskMapper;
    this.assignmentMapper = assignmentMapper;
    this.eventPublisher = eventPublisher;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull TaskDto createTask(@Nonnull CreateTaskCommand createCommand) {
    final Space space =
        spaceRepository
            .findById(createCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createCommand.spaceId()));

    final SpaceMember creator =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCommand.creatorUserId(),
                space.getSpaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final Set<Label> labels =
        labelRepository.findByIdsInSpace(
            createCommand.labelIds(), space.getSpaceId(), NoLoadStrategy.instance());

    final Task task =
        taskDomainService.createTask(
            space,
            createCommand.title(),
            createCommand.statement(),
            createCommand.drafted(),
            labels,
            creator);

    taskRepository.add(task);

    eventPublisher.publish(task.extractDomainEvents());

    return taskMapper.toAppDto(task, creator, creator.getUser(), space, labels, null);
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
            .findById(assignCommand.teamId(), Team.LoadStrategy.LOAD_WITH_MEMBERS)
            .orElseThrow(() -> new TeamNotFoundException(assignCommand.teamId()));

    // fetch the advisors
    final Set<UserId> advisorUserIds = assignCommand.advisorUserIds();
    final Set<SpaceMember> advisors =
        spaceMemberRepository.findByUserIdsInSpaceOfTask(
            advisorUserIds, task.getTaskId(), SpaceMember.LoadStrategy.LOAD_WITH_USER);
    if (advisorUserIds.size() != advisors.size()) {
      // TODO: give feedback on which advisor was not found
      // TODO: use a specific SpaceMemberNotFoundError (e.g. for advisors/candidates/organizer)
      throw new SpaceMemberNotFoundException();
    }

    // assign the task
    taskDomainService.assignTask(task, team, advisors);

    // publish events
    eventPublisher.publish(task.extractDomainEvents());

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
        task, space.getSpaceId(), team, advisors, advisorUsers, team.getMembers(), teamMemberUsers);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<TaskSummaryDto> listTasks(@Nonnull Query<Task> query) {
    final CursoredPage<TaskEntityDto> tasks =
        taskQueryRepository.findAll(query, TaskSummaryDto.STATEMENT_SUMMARY_CUTOFF);
    return taskMapper.toSummaryAppDto(tasks);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull TaskDto getTask(@Nonnull GetTaskQuery query) {
    // load the task with its space, creator (with user), and assignment (with assigned team and
    // team leader).
    final Task task =
        taskRepository
            .findById(query.taskId(), LoadStrategy.LOAD_PLAN_1)
            .orElseThrow(() -> new TaskNotFoundException(query.taskId()));

    AssignmentSummaryDto assignmentSummaryDto = null;
    if (task.isAssigned()) {
      // fetch user information of the team leader
      final User teamLeaderUser =
          userRepository
              .findById(task.getAssignedTeamNotNull().getLeaderUserId(), NoLoadStrategy.instance())
              .orElse(null);

      assignmentSummaryDto =
          assignmentMapper.toSummaryAppDto(
              task.getProgressNotNull(),
              task.getScore(),
              task.isPublished(),
              task.getLastActiveAtNotNull(),
              task.getAssignedTeamNotNull(),
              teamLeaderUser);
    }

    // fetch labels
    final Set<Label> labels =
        labelRepository.findOfTask(task.getTaskId(), NoLoadStrategy.instance());

    final SpaceMember taskCreator = task.getCreator();
    return taskMapper.toAppDto(
        task, taskCreator, taskCreator.getUser(), task.getSpace(), labels, assignmentSummaryDto);
  }
}
