/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TaskGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class TaskSeeder {

  private final TaskGenerator taskGenerator;
  private final LabelSeeder labelSeeder;
  private final SpaceSeeder spaceSeeder;

  @Inject
  TaskSeeder(
      @Nonnull TaskGenerator taskGenerator,
      @Nonnull LabelSeeder labelSeeder,
      @Nonnull SpaceSeeder spaceSeeder) {
    this.taskGenerator = taskGenerator;
    this.labelSeeder = labelSeeder;
    this.spaceSeeder = spaceSeeder;
  }

  public @Nonnull Task createTask(@Nonnull Space space) {
    return taskGenerator.generateTask(space.getOrganizer(), TaskModel.ofDefault());
  }

  public @Nonnull Task createTask(@Nonnull Set<Label> availableLabels) {
    final Space space = spaceSeeder.createSpace();
    return taskGenerator.generateTask(space.getOrganizer(), TaskModel.ofDefault(), availableLabels);
  }

  public @Nonnull Task createTask(@Nonnull TaskModel taskModel) {
    final Space space = spaceSeeder.createSpace();
    return taskGenerator.generateTask(space.getOrganizer(), taskModel);
  }

  public @Nonnull Task createTask() {
    final Space space = spaceSeeder.createSpace();
    return taskGenerator.generateTask(space.getOrganizer(), TaskModel.ofDefault());
  }

  public @Nonnull Task createPopulatedTask() {
    final Space space = spaceSeeder.createSpace();
    final Set<Label> labels = labelSeeder.createLabels(space);
    return taskGenerator.generateTask(space.getOrganizer(), TaskModel.ofDefault(), labels);
  }

  public @Nonnull Set<Task> createTasks(
      @Nonnull SpaceMember creator, @Nonnull TaskModel taskModel, int count) {
    return taskGenerator.generateTasks(
        creator, emptySet(), taskModel, AppModel.getDefaultTaskCreationRange(), count);
  }

  public @Nonnull Set<Task> createTasks(
      @Nonnull SpaceMember creator,
      @Nonnull TaskModel taskModel,
      @Nonnull TimeRange timeRange,
      int count) {
    return taskGenerator.generateTasks(creator, emptySet(), taskModel, timeRange, count);
  }

  public @Nonnull Task createTask(@Nonnull SpaceMember creator, @Nonnull TaskModel taskModel) {
    return taskGenerator.generateTask(creator, taskModel);
  }

  public @Nonnull Task createTask(
      @Nonnull SpaceMember creator,
      @Nonnull TaskModel taskModel,
      @Nonnull Set<Label> availableLabels) {
    return taskGenerator.generateTask(creator, taskModel, availableLabels);
  }

  public @Nonnull Task createTask(@Nonnull Space space, @Nonnull Set<Label> availableLabels) {
    return taskGenerator.generateTask(space.getOrganizer(), TaskModel.ofDefault(), availableLabels);
  }

  public @Nonnull Set<Task> createPopulatedTasks(
      @Nonnull SpaceMember creator, @Nonnull Set<Label> availableLabels) {
    return taskGenerator.generateTasks(creator, availableLabels, TaskModel.ofDefault());
  }
}
