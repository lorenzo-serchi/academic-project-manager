/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Comparator;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TaskDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.BinomialPointProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class TaskGenerator {

  // parameters
  private static final int ORGANIZER_TASKS_PER_SPACE_AVG = 30;
  private static final int CANDIDATE_TASKS_PER_SPACE_AVG = 2;

  // distributions
  private static final Function<Set<Label>, Set<Label>> ASSIGNED_LABELS =
      availableLabels -> {
        final Faker faker = GenerationContext.ofDefault().faker();
        Set<Label> randomSet =
            availableLabels.stream()
                .filter(label -> faker.random().nextBoolean())
                .collect(Collectors.toSet());
        if (randomSet.isEmpty() && !availableLabels.isEmpty()) {
          randomSet =
              Set.of(
                  faker
                      .options()
                      .option(
                          availableLabels.stream()
                              .sorted(Comparator.comparing(Label::getIdNonNull))
                              .toArray(Label[]::new)));
        }
        return randomSet;
      };
  private static final BiFunction<Space, Integer, BinomialPointProcess> TASK_CREATION_PROCESS =
      (space, averageCount) ->
          BinomialPointProcess.fromAverage(
              Space.MAX_TASKS, averageCount, AppModel.getDefaultTaskCreationRange());

  private final TaskDomainService taskDomainService;
  private final TaskEventPublisher taskEventPublisher;

  @Inject
  TaskGenerator(
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TaskEventPublisher taskEventPublisher) {
    this.taskDomainService = taskDomainService;
    this.taskEventPublisher = taskEventPublisher;
  }

  public @Nonnull TaskCreationCommand.Builder generateTaskCreationCommand(
      @Nonnull Space space,
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TaskModel taskModel) {
    final ModelGenerator<TaskModel> modelGenerator = ModelGenerator.fromModel(taskModel);
    return TaskCreationCommand.newBuilder()
        .spaceId(space.getSpaceId())
        .title(modelGenerator.generateField(TaskModel::title))
        .statement(modelGenerator.generateField(TaskModel::statement))
        .drafted(modelGenerator.generateField(m -> m.drafted(creator)))
        .labelIds(
            ASSIGNED_LABELS.apply(availableLabels).stream()
                .map(Label::getLabelId)
                .collect(Collectors.toSet()))
        .creatorUserId(creator.getUserId());
  }

  public @Nonnull Task generateTask(@Nonnull SpaceMember creator, @Nonnull TaskModel taskModel) {
    return doGenerateTask(
        creator,
        emptySet(),
        taskModel,
        InstantUtils.randomBetween(AppModel.getDefaultTaskCreationRange()));
  }

  public @Nonnull Task generateTask(
      @Nonnull SpaceMember creator,
      @Nonnull TaskModel taskModel,
      @Nonnull Set<Label> availableLabels) {
    return doGenerateTask(
        creator,
        availableLabels,
        taskModel,
        InstantUtils.randomBetween(AppModel.getDefaultTaskCreationRange()));
  }

  public @Nonnull Set<Task> generateTasks(
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TaskModel taskModel,
      @Nonnull TimeRange timeRange,
      int count) {
    return doGenerateTasks(creator, availableLabels, taskModel, timeRange, count);
  }

  public @Nonnull Set<Task> generateTasks(
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TaskModel taskModel) {
    final int tasksCountAverage =
        switch (creator.getRole()) {
          case ORGANIZER -> ORGANIZER_TASKS_PER_SPACE_AVG;
          case CANDIDATE -> CANDIDATE_TASKS_PER_SPACE_AVG;
          default -> throw new IllegalStateException("Unexpected value: " + creator.getRole());
        };
    return TASK_CREATION_PROCESS
        .apply(creator.getSpace(), tasksCountAverage)
        .mapInstants(createdAt -> doGenerateTask(creator, availableLabels, taskModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Set<Task> doGenerateTasks(
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TaskModel taskModel,
      @Nonnull TimeRange timeRange,
      int count) {
    return TimeDistribution.ofUniform(timeRange.getDuration())
        .sampleInstants(timeRange.start(), count)
        .map(createdAt -> doGenerateTask(creator, availableLabels, taskModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Task doGenerateTask(
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TaskModel taskModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<TaskModel> modelGenerator = ModelGenerator.fromModel(taskModel);
    final Task task =
        taskDomainService.createTask(
            modelGenerator.generateField(TaskModel::title),
            modelGenerator.generateField(TaskModel::statement),
            modelGenerator.generateField(m -> m.drafted(creator)),
            ASSIGNED_LABELS.apply(availableLabels),
            creator,
            createdAt);
    taskEventPublisher.publish(task.extractDomainEvents());
    return task;
  }
}
