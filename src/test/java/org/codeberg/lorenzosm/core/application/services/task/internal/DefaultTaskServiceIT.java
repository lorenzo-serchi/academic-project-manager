/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.task.internal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.testsupport.persistence.performance.QueryEfficiencyIT;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TaskGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.LabelSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.SpaceSeeder;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


@QuarkusTest
@ExtendWith(InstancioExtension.class)
class DefaultTaskServiceIT extends QueryEfficiencyIT {

  @Inject SpaceSeeder spaceSeeder;
  @Inject LabelSeeder labelSeeder;

  @Inject DefaultTaskService taskService;

  @Test
  void an_organizer_is_able_to_create_a_task_in_their_space() {
    // populate DB with a space
    final Space space = spaceSeeder.createSpace();
    final Set<Label> labels = labelSeeder.createLabels(space);

    final CreateTaskCommand createCommand = TaskGenerator.generateCreateTaskCommand(space, labels);
    assertDoesNotThrow(() -> taskService.createTask(createCommand));
  }

  @Test
  void creates_a_task_with_8_queries() {
    // populate DB with a space and labels
    final Space space = spaceSeeder.createSpace();
    final Set<Label> labels = labelSeeder.createLabels(space);

    final CreateTaskCommand createCommand = TaskGenerator.generateCreateTaskCommand(space, labels);

    clearContext();
    taskService.createTask(createCommand);
    flushChanges();

    assertStatementCount(8);

    // [3 selects] fetch space, creator, and labels
    // [2 selects] domain logic checks
    // [1 select] [jpa] fetches next id for task
    assertSelectCount(6);

    // [2 inserts] [jpa] inserts task and task_label
    assertInsertCount(2);
  }
}
