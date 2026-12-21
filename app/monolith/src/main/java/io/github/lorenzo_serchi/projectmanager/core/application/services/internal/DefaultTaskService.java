/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TaskMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.LabelQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TaskQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TaskEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TaskService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task.TaskLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TaskDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.TaskAssignmentRequestDomainService;

@Dependent
public class DefaultTaskService extends AbstractApplicationService<Task> implements TaskService {

  private final Clock clock;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TaskDomainService taskDomainService;
  private final TaskRepository taskRepository;
  private final TaskQueryRepository taskQueryRepository;
  private final TaskMapper taskMapper;
  private final TaskEventPublisher eventPublisher;
  private final TaskAssignmentRequestDomainService taskAssignmentRequestDomainService;

  @Inject
  public DefaultTaskService(
      @Nonnull Clock clock,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TaskRepository taskRepository,
      @Nonnull TaskQueryRepository taskQueryRepository,
      @Nonnull TaskMapper taskMapper,
      @Nonnull TaskEventPublisher eventPublisher,
      TaskAssignmentRequestDomainService taskAssignmentRequestDomainService) {
    super(taskRepository);
    this.clock = clock;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.taskDomainService = taskDomainService;
    this.taskRepository = taskRepository;
    this.taskQueryRepository = taskQueryRepository;
    this.taskMapper = taskMapper;
    this.eventPublisher = eventPublisher;
    this.taskAssignmentRequestDomainService = taskAssignmentRequestDomainService;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TaskDto createTask(
      @Nonnull TaskCreationCommand creationCmd, @Nonnull TaskFetchOptions fetchOptions) {
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorUserId())
                    .and(spaceOfTheSpaceMemberHasId(creationCmd.spaceId())),
                Loading.with(SpaceMemberLoadableField.USER)
                    .andWith(SpaceMemberLoadableField.SPACE)
                    .build())
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorUserId()));
    creator
        .getSpace()
        .setLoadedStats(
            spaceStatisticRepository.loadAll(
                statisticTypeIsIn(SpaceStatisticType.TOTAL_TASKS)
                    .and(spaceOfStatisticIs(creator.getSpace()))));
    final Set<Label> labels =
        labelRepository.loadAll(
            labelIdIsIn(creationCmd.labelIds()).and(spaceOfTheLabelIs(creator.getSpace())),
            Loading.with(LabelLoadableField.SPACE).build());

    final Task task =
        taskDomainService.createTask(
            creationCmd.title(),
            creationCmd.statement(),
            creationCmd.drafted(),
            labels,
            creator,
            clock.instant());

    eventPublisher.publish(task.extractDomainEvents());

    return constructDto(task, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TaskDto updateTask(
      @Nonnull TaskUpdateCommand updateCmd, @Nonnull TaskFetchOptions fetchOptions) {
    final Task task =
        loadTask(
            updateCmd.taskId(),
            fetchOptions,
            Loading.with(updateCmd.drafted() != null ? Set.of(TaskLoadableField.SPACE) : emptySet())
                .build());
    final Instant now = clock.instant();

    final NonNullableUpdate<TaskTitle> titleUpdate = updateCmd.title();
    if (titleUpdate != null) {
      taskDomainService.changeTaskTitle(task, titleUpdate.get(), now);
    }
    final NonNullableUpdate<TaskStatement> statementUpdate = updateCmd.statement();
    if (statementUpdate != null) {
      taskDomainService.changeTaskStatement(task, statementUpdate.get(), now);
    }
    final NonNullableUpdate<Boolean> draftedStatusUpdate = updateCmd.drafted();
    if (draftedStatusUpdate != null) {
      taskDomainService.changeTaskDraftedStatus(task, draftedStatusUpdate.get());
    }

    eventPublisher.publish(task.extractDomainEvents());

    return constructDto(task, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void addLabelToTask(@Nonnull TaskLabelAssignmentCommand command) {
    final Task task =
        taskRepository
            .loadById(command.taskId(), Loading.with(TaskLoadableField.SPACE).build())
            .orElseThrow(() -> TaskException.ofNotFound(command.taskId()));
    final Label label =
        labelRepository
            .loadById(command.labelId(), Loading.with(LabelLoadableField.SPACE).build())
            .orElseThrow(() -> LabelException.ofNotFound(command.labelId()));
    taskDomainService.addLabel(task, label, clock.instant());
    eventPublisher.publish(task.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removeLabelFromTask(@Nonnull TaskLabelAssignmentCommand command) {
    final Task task =
        taskRepository
            .loadById(command.taskId())
            .orElseThrow(() -> TaskException.ofNotFound(command.taskId()));
    final Label label =
        labelRepository
            .loadById(command.labelId())
            .orElseThrow(() -> LabelException.ofNotFound(command.labelId()));
    taskDomainService.removeLabel(task, label, clock.instant());
    eventPublisher.publish(task.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneTask(@Nonnull TaskIdExt taskId) {
    final Task task =
        taskRepository
            .loadById(
                taskId,
                Loading.with(TaskLoadableField.SPACE).lockingWith(LockType.OPTIMISTIC).build())
            .orElseThrow(() -> TaskException.ofNotFound(taskId));
    taskDomainService.tombstoneTask(task, clock.instant());
    eventPublisher.publish(task.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<TaskDto> listTasks(@Nonnull TaskListQuery query) {
    final CursoredPage<TaskEntityDto> tasks = taskQueryRepository.findAll(query);
    return taskMapper.toAppPageDto(tasks, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TaskDto getTask(@Nonnull TaskFetchQuery query) {
    final Task task = loadTask(query.taskId(), query.fetchOptions());
    return constructDto(task, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TaskCapabilities<DomainCapability> getCapabilities(
      @Nonnull TaskIdExt taskId, @Nullable UserIdExt userId) {
    final Task task =
        taskRepository.loadById(taskId).orElseThrow(() -> TaskException.ofNotFound(taskId));
    return doGetCapabilities(task, userId);
  }

  /**
   * Loads the task based on {@code loadStrategy}, and alongside its {@code creator} (and its {@code
   * user}), {@code assignment}, and {@code space} based on {@code fetchOptions}.
   *
   * @see #constructDto(Task, TaskFetchOptions)
   */
  private @Nonnull Task loadTask(
      @Nonnull TaskIdExt taskId,
      @Nonnull TaskFetchOptions fetchOptions,
      @Nonnull EntityLoadStrategy<TaskLoadableField> baseLoadStrategy) {
    final Set<TaskLoadableField> additionalFieldsToLoad = new HashSet<>();
    for (TaskFetchOptionalField fieldToInclude : fetchOptions.fieldsToInclude()) {
      switch (fieldToInclude) {
        case CREATOR -> additionalFieldsToLoad.add(TaskLoadableField.CREATOR_USER);
        case ASSIGNMENT -> additionalFieldsToLoad.add(TaskLoadableField.ASSIGNMENT);
        case SPACE_ID, SPACE_NAME, CAPABILITIES ->
            additionalFieldsToLoad.add(TaskLoadableField.SPACE);
      }
    }

    return taskRepository
        .loadById(
            taskId,
            EntityLoadStrategy.copyOf(baseLoadStrategy).andWith(additionalFieldsToLoad).build())
        .orElseThrow(() -> TaskException.ofNotFound(taskId));
  }

  private @Nonnull Task loadTask(
      @Nonnull TaskIdExt taskId, @Nonnull TaskFetchOptions fetchOptions) {
    return loadTask(taskId, fetchOptions, EntityLoadStrategy.ofDefault());
  }

  /**
   * Constructs a {@code TaskDto} from the provided {@code task} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: {@code task} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and {@code user}) - if {@link TaskFetchOptionalField#CREATOR CREATOR} is
   *       required in {@code fetchOptions}.
   *   <li>{@code assignment} - if {@link TaskFetchOptionalField#ASSIGNMENT ASSIGNMENT} is required
   *       in {@code fetchOptions}.
   *   <li>{@code space} - if {@link TaskFetchOptionalField#SPACE_ID SPACE_ID}, or {@link
   *       TaskFetchOptionalField#SPACE_NAME SPACE_NAME}, or {@link
   *       TaskFetchOptionalField#CAPABILITIES CAPABILITIES} are required in {@code fetchOptions}.
   * </ul>
   *
   * @see #loadTask(TaskIdExt, TaskFetchOptions)
   */
  private @Nonnull TaskDto constructDto(
      @Nonnull Task task, @Nonnull TaskFetchOptions fetchOptions) {
    // optionally fetch labels
    final CursoredPage<LabelEntityDto> taskLabels =
        fetchOptions.fieldsToInclude().contains(TaskFetchOptionalField.LABELS)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAssignedToTask(task))
                    .sortBy(fetchOptions.labelsSortRules())
                    .limit(fetchOptions.labelsLimit())
                    .build())
            : null;

    // optionally calculate capabilities
    final TaskCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(TaskFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(task, fetchOptions.requesterUserId())
            : null;

    return taskMapper.toAppDto(
        task, taskLabels, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>0-2 queries are performed.
   * </ul>
   */
  private @Nonnull TaskCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull Task task, @Nullable UserIdExt userId) {
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(task.getSpace())),
                    Loading.with(SpaceMemberLoadableField.SPACE).build())
                .orElse(null)
            : null;
    return new TaskCapabilities<>(
        taskDomainService.canChangeTaskTitle(task),
        taskDomainService.canChangeTaskStatement(task),
        taskDomainService.canDraftTask(task),
        taskDomainService.canUnDraftTask(task),
        taskAssignmentRequestDomainService.canRequestTask(task, userAsSpaceMember),
        taskDomainService.canAddLabelsToTask(task),
        taskDomainService.canRemoveLabelsFromTask(task),
        taskDomainService.canTombstoneTask(task),
        taskDomainService.canAssignTask(task),
        taskDomainService.canRemoveAssignmentFromTask(task));
  }
}
