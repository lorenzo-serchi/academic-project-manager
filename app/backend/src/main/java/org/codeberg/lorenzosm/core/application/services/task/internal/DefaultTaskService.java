/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.AddLabelToTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.AssignmentMapper;
import org.codeberg.lorenzosm.core.application.mappers.LabelMapper;
import org.codeberg.lorenzosm.core.application.mappers.TaskMapper;
import org.codeberg.lorenzosm.core.application.services.task.TaskService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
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
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;
import org.codeberg.lorenzosm.core.domain.services.TaskDomainService;

@Dependent
public class DefaultTaskService extends AbstractApplicationService<Task> implements TaskService {

  private final LabelRepository labelRepository;
  private final LabelMapper labelMapper;
  private final SpaceRepository spaceRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final UserRepository userRepository;
  private final TaskDomainService taskDomainService;
  private final TaskRepository taskRepository;
  private final TaskQueryRepository taskQueryRepository;
  private final TaskMapper taskMapper;
  private final TaskEventPublisher eventPublisher;
  private final AssignmentMapper assignmentMapper;
  private final RequestDomainService requestDomainService;

  @Inject
  public DefaultTaskService(
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelMapper labelMapper,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TaskRepository taskRepository,
      @Nonnull TaskQueryRepository taskQueryRepository,
      @Nonnull TaskMapper taskMapper,
      @Nonnull TaskEventPublisher eventPublisher,
      @Nonnull AssignmentMapper assignmentMapper,
      @Nonnull RequestDomainService requestDomainService) {
    super(taskQueryRepository);
    this.labelRepository = labelRepository;
    this.labelMapper = labelMapper;
    this.spaceRepository = spaceRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.userRepository = userRepository;
    this.taskDomainService = taskDomainService;
    this.taskRepository = taskRepository;
    this.taskQueryRepository = taskQueryRepository;
    this.taskMapper = taskMapper;
    this.eventPublisher = eventPublisher;
    this.assignmentMapper = assignmentMapper;
    this.requestDomainService = requestDomainService;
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

    // determine if the user can request the task
    final boolean userCanRequest =
        requestDomainService.isTaskRequestableByUser(task, createCommand.creatorUserId());

    return taskMapper.toAppDto(
        task, creator, creator.getUser(), space, labels, null, userCanRequest);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<TaskSummaryDto> listTasks(
      @Nonnull Query<Task, TaskCursor> query) {
    final CursoredPage<TaskEntityDto> tasks =
        taskQueryRepository.findAll(
            query,
            TaskSummaryDto.STATEMENT_SUMMARY_HEADLINE_MAX_WORDS,
            TaskSummaryDto.STATEMENT_SUMMARY_CUTOFF);
    return taskMapper.toListableAppDtos(tasks);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull TaskDto getTask(@Nonnull GetTaskQuery query) {

    final Task.LoadStrategy taskLoadStrategy;
    if (query.includeAssignment()) {
      // load the task with its space, creator (with user), and assignment (with assigned team and
      // team leader).
      taskLoadStrategy = LoadStrategy.LOAD_PLAN_1;
    } else {
      // load the task with its space, and creator (with user).
      taskLoadStrategy = LoadStrategy.LOAD_WITH_SPACE_AND_CREATOR;
    }
    final Task task =
        taskRepository
            .findById(query.taskId(), taskLoadStrategy)
            .orElseThrow(() -> new TaskNotFoundException(query.taskId()));

    // add assignment information
    AssignmentSummaryDto assignmentSummaryDto = null;
    if (query.includeAssignment()) {
      final Assignment assignment = task.getAssignment();
      if (assignment != null) {
        // fetch user information of the team leader
        final User teamLeaderUser =
            userRepository
                .findById(assignment.getTeam().getLeaderUserId(), NoLoadStrategy.instance())
                .orElse(null);

        assignmentSummaryDto =
            assignmentMapper.toSummaryAppDto(
                assignment, task, assignment.getTeam(), null, teamLeaderUser);
      }
    }

    // fetch labels
    final Set<Label> labels =
        labelRepository.findOfTask(task.getTaskId(), NoLoadStrategy.instance());

    // determine if the user can request the task
    final boolean userCanRequest =
        requestDomainService.isTaskRequestableByUser(task, query.userId());

    final SpaceMember taskCreator = task.getCreator();
    return taskMapper.toAppDto(
        task,
        taskCreator,
        taskCreator.getUser(),
        task.getSpace(),
        labels,
        assignmentSummaryDto,
        userCanRequest);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull Set<LabelSummaryDto> addLabelToTask(@Nonnull AddLabelToTaskCommand command) {
    final Task task =
        taskRepository
            .findById(command.taskId(), LoadStrategy.LOAD_WITH_SPACE_AND_LABELS)
            .orElseThrow(() -> new TaskNotFoundException(command.taskId()));
    final Label label =
        labelRepository
            .findById(command.labelId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new LabelNotFoundException(command.labelId()));

    taskDomainService.addLabel(task, label);

    eventPublisher.publish(task.extractDomainEvents());

    return task.getLabels().stream().map(labelMapper::toSummaryAppDto).collect(Collectors.toSet());
  }
}
