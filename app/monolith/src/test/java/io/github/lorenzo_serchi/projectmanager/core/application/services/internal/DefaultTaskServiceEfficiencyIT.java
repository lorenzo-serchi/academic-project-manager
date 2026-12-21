/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.util.persistence.performance.QueryEfficiencyIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TaskGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import org.junit.jupiter.api.Test;

@QuarkusTest
class DefaultTaskServiceEfficiencyIT extends QueryEfficiencyIT {

  @Inject SpaceSeeder spaceSeeder;
  @Inject LabelSeeder labelSeeder;
  @Inject TaskGenerator taskGenerator;

  // SUT
  @Inject DefaultTaskService taskService;

  @Test
  void creates_a_task_with_10_queries_at_a_minimum() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // with labels
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a task creation command
    final TaskCreationCommand taskCreationCmd =
        taskGenerator
            .generateTaskCreationCommand(space, space.getOrganizer(), labels, TaskModel.ofDefault())
            .build();

    // When
    clearContext();
    // FIXME [test] change this to a worst-case-scenario (include every optional field)
    taskService.createTask(taskCreationCmd, TaskFetchOptions.ofDefault());
    flushChanges();

    // Then
    assertStatementCount(10);

    // [3 selects] fetch creator (with its space and user), TOTAL_TASKS space statistic, and labels
    // [1 select] [jpa] fetches next id for task
    assertSelectCount(4);

    // [2 inserts] update task statistics (total and drafted/available tasks)
    // [2 inserts] [jpa] inserts task and task_label
    // [1 insert] [outbox] event for task creation
    assertInsertCount(5);

    // [1 delete] [outbox] event for task creation
    assertDeleteCount(1);
  }
}
