/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task.TaskLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException.TaskError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TaskGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TaskSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultTaskServiceIT extends ApplicationServiceIT {

  private static final int SPACE_MAX_TASKS = 200;
  private static final int TASK_MAX_LABELS = 10;

  @Inject TransactionUtils txUtils;
  @Inject TaskSeeder taskSeeder;
  @Inject TaskGenerator taskGenerator;
  @Inject TaskRepository taskRepository;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject SpaceMemberService spaceMemberService;
  @Inject LabelSeeder labelSeeder;

  // SUT
  @Inject DefaultTaskService taskService;

  @Test
  void successfully_creates_a_task_with_the_organizer_as_creator() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // with labels
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a valid task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, space.getOrganizer(), labels, TaskModel.ofDefault())
            .build();

    // When
    final TaskDto createdTask =
        taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                taskRepository.loadById(
                    TaskIdExt.of(createdTask.id()),
                    Loading.with(TaskLoadableField.SPACE)
                        .andWith(TaskLoadableField.LABELS)
                        .build())))
        .hasValueSatisfying(task -> {
          assertThat(task.getSpace().getSpaceId()).isEqualTo(taskCreationCmd.spaceId());
          assertThat(task.getTitle()).isEqualTo(taskCreationCmd.title());
          assertThat(task.getStatement()).isEqualTo(taskCreationCmd.statement());
          assertThat(task.isDrafted()).isEqualTo(taskCreationCmd.drafted());
          assertThat(task.getLabels().stream().map(Label::getLabelId).collect(Collectors.toSet()))
              .containsExactlyInAnyOrderElementsOf(taskCreationCmd.labelIds());
          assertThat(task.getCreatorUserId()).isEqualTo(taskCreationCmd.creatorUserId());
        });
  }

  @Test
  void successfully_creates_a_drafted_task_with_a_candidate_as_creator() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a valid task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, candidate, labels, TaskModel.ofDefault())
            .drafted(true)
            .build();

    // When
    final TaskDto createdTask =
        taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                taskRepository.loadById(
                    TaskIdExt.of(createdTask.id()),
                    Loading.with(TaskLoadableField.SPACE)
                        .andWith(TaskLoadableField.LABELS)
                        .build())))
        .hasValueSatisfying(task -> {
          assertThat(task.getSpace().getSpaceId()).isEqualTo(taskCreationCmd.spaceId());
          assertThat(task.getTitle()).isEqualTo(taskCreationCmd.title());
          assertThat(task.getStatement()).isEqualTo(taskCreationCmd.statement());
          assertThat(task.isDrafted()).isEqualTo(taskCreationCmd.drafted());
          assertThat(task.getLabels().stream().map(Label::getLabelId).collect(Collectors.toSet()))
              .containsExactlyInAnyOrderElementsOf(taskCreationCmd.labelIds());
          assertThat(task.getCreatorUserId()).isEqualTo(taskCreationCmd.creatorUserId());
        });
  }

  @Test
  void creates_a_task_with_a_candidate_as_the_creator_only_if_it_is_drafted() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a task creation command that attempts to set the task as not drafted
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, candidate, labels, TaskModel.ofDefault())
            .drafted(false)
            .build();

    // Then
    assertThatThrownBy(() -> taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TaskException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(TaskError.NON_DRAFTED_CREATABLE_ONLY_BY_ORGANIZER));
  }

  @Test
  void a_space_advisor_cannot_create_a_task() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // an advisor in the space
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofAdvisor());

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a valid task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, advisor, labels, TaskModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() -> taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TaskException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(TaskError.CREATABLE_ONLY_BY_ORGANIZER_OR_CANDIDATE));
  }

  @Test
  void creates_a_task_only_if_the_title_is_unique() {
    // Given
    // an existing task
    final Task existingTask = taskSeeder.createTask();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(existingTask.getSpace());

    // a task creation command with title equal to that of the existing task
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(
                existingTask.getSpace(),
                existingTask.getCreator(),
                labels,
                TaskModel.newBuilder().title(existingTask.getTitle()).build())
            .build();

    // Then
    assertThatThrownBy(() -> taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TaskException.class,
            e -> assertThat(e.domainError()).isEqualTo(TaskError.EXISTS_WITH_TITLE));
  }

  @Test
  void creates_a_task_only_if_the_space_has_not_reached_its_maximum_allowed_tasks() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // SPACE_MAX_TASKS tasks in the space
    taskSeeder.createTasks(space.getOrganizer(), TaskModel.ofDefault(), SPACE_MAX_TASKS);

    // a valid task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, space.getOrganizer(), labels, TaskModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() -> taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.TASKS_LIMIT_REACHED));
  }

  @Test
  void creates_a_task_only_if_the_candidate_that_creates_it_has_not_left_the_space() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // make the candidate leave the space
    spaceMemberService.leaveSpace(candidate.getSpaceMemberId());

    // a valid task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, candidate, labels, TaskModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOf(TaskException.class);
  }

  @Test
  void successfully_changes_the_task_title() {
    // Given
    // a task
    final Task task = taskSeeder.createTask();

    // a valid command that updates the task's title
    final TaskUpdateCommand updateCmd =
        TaskUpdateCommand.newBuilder(task.getTaskId())
            .title(ModelGenerator.fromModel(TaskModel.ofDefault()).generateField(TaskModel::title))
            .build();

    // When
    taskService.updateTask(updateCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> taskRepository.loadById(task.getTaskId()).map(Task::getTitle)))
        .contains(updateCmd.title().get());
  }

  @Test
  void changes_the_task_title_only_if_the_new_title_is_unique() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // two tasks in the same space
    final Task firstTask = taskSeeder.createTask(space);
    final Task secondTask = taskSeeder.createTask(space);

    // a command that updates the second task's title to that of the first
    final TaskUpdateCommand updateCmd =
        TaskUpdateCommand.newBuilder(secondTask.getTaskId()).title(firstTask.getTitle()).build();

    // Then
    assertThatThrownBy(() -> taskService.updateTask(updateCmd, TaskFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TaskException.class,
            e -> assertThat(e.domainError()).isEqualTo(TaskError.EXISTS_WITH_TITLE));
  }

  @Test
  void successfully_changes_the_task_statement() {
    // Given
    // a task
    final Task task = taskSeeder.createTask();

    // a valid command that updates the task's statement
    final TaskUpdateCommand updateCmd =
        TaskUpdateCommand.newBuilder(task.getTaskId())
            .statement(
                ModelGenerator.fromModel(TaskModel.ofDefault()).generateField(TaskModel::statement))
            .build();

    // When
    taskService.updateTask(updateCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> taskRepository.loadById(task.getTaskId()).map(Task::getStatement)))
        .contains(updateCmd.statement().get());
  }

  @Test
  void successfully_drafts_a_task() {
    // Given
    // an undrafted task
    final Task task = taskSeeder.createTask(TaskModel.ofNotDrafted());

    // a valid command that drafts the task
    final TaskUpdateCommand updateCmd =
        TaskUpdateCommand.newBuilder(task.getTaskId()).drafted(true).build();

    // When
    taskService.updateTask(updateCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> taskRepository.loadById(task.getTaskId())))
        .hasValueSatisfying(updatedTask -> assertThat(updatedTask.isDrafted()).isTrue());
  }

  @Test
  void successfully_undrafts_a_task() {
    // Given
    // a drafted task
    final Task task = taskSeeder.createTask(TaskModel.ofDrafted());

    // a valid command that undrafts the task
    final TaskUpdateCommand updateCmd =
        TaskUpdateCommand.newBuilder(task.getTaskId()).drafted(false).build();

    // When
    taskService.updateTask(updateCmd, TaskFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> taskRepository.loadById(task.getTaskId())))
        .hasValueSatisfying(updatedTask -> assertThat(updatedTask.isDrafted()).isFalse());
  }

  @Test
  void successfully_assigns_a_label_to_a_task() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a task with no labels assigned
    final Task task = taskSeeder.createTask(space);

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that assigns the label to the task
    final TaskLabelAssignmentCommand labelAssignmentCmd =
        new TaskLabelAssignmentCommand(task.getTaskId(), targetLabel.getLabelId());

    // When
    taskService.addLabelToTask(labelAssignmentCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                taskRepository.loadById(
                    task.getTaskId(), Loading.with(TaskLoadableField.LABELS).build())))
        .hasValueSatisfying(
            updatedTask -> assertThatCollection(updatedTask.getLabels()).contains(targetLabel));
  }

  @Test
  void assigns_a_label_to_a_task_only_if_it_is_not_already_assigned() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a task with some labels assigned
    final Task task = taskSeeder.createTask(space, labels);

    // an already assigned label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                task.getLabels().stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a command that re-assigns a label to the task
    final TaskLabelAssignmentCommand labelAssignmentCmd =
        new TaskLabelAssignmentCommand(task.getTaskId(), targetLabel.getLabelId());

    // Then
    assertThatThrownBy(() -> taskService.addLabelToTask(labelAssignmentCmd))
        .isInstanceOfSatisfying(
            TaskException.class,
            e -> assertThat(e.domainError()).isEqualTo(TaskError.LABEL_ALREADY_ASSIGNED));
  }

  @Test
  void assigns_a_label_to_a_task_only_if_its_maximum_number_of_labels_has_not_been_reached() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // TASK_MAX_LABELS + 1 labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, TASK_MAX_LABELS);
    final Label limitBreakingLabel = labelSeeder.createLabel(space);

    // a task with no labels assigned
    final Task task = taskSeeder.createTask(space);

    // TASK_MAX_LABELS labels assigned to the FAQ
    for (Label label : labels) {
      taskService.addLabelToTask(
          new TaskLabelAssignmentCommand(task.getTaskId(), label.getLabelId()));
    }

    // Then
    assertThatThrownBy(() ->
            taskService.addLabelToTask(
                new TaskLabelAssignmentCommand(task.getTaskId(), limitBreakingLabel.getLabelId())))
        .isInstanceOfSatisfying(
            TaskException.class,
            e -> assertThat(e.domainError()).isEqualTo(TaskError.LABELS_LIMIT_REACHED));
  }

  @Test
  void successfully_removes_a_label_from_a_task() {
    // Given
    // a task
    final Task task = taskSeeder.createPopulatedTask();

    // a target label to remove
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                task.getLabels().stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that removes the label from the task
    final TaskLabelAssignmentCommand labelRemovalCommand =
        new TaskLabelAssignmentCommand(task.getTaskId(), targetLabel.getLabelId());

    // When
    taskService.removeLabelFromTask(labelRemovalCommand);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                taskRepository.loadById(
                    task.getTaskId(), Loading.with(TaskLoadableField.LABELS).build())))
        .hasValueSatisfying(updatedTask -> {
          assertThatCollection(updatedTask.getLabels()).doesNotContain(targetLabel);
        });
  }
}
