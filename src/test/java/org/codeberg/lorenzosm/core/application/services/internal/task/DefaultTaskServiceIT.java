/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.internal.task;

import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.UNLOCKED_SPACE_MODEL;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.application.dto.task.in.AssignTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.services.task.internal.DefaultTaskService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.persistence.performance.QueryEfficiencyIT;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TaskGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.LabelSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.SpaceMemberSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.SpaceSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.TaskSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.TeamSeeder;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


@QuarkusTest
@ExtendWith(InstancioExtension.class)
class DefaultTaskServiceIT extends QueryEfficiencyIT {

  @Inject SpaceSeeder spaceSeeder;
  @Inject LabelSeeder labelSeeder;
  @Inject TaskSeeder taskSeeder;
  @Inject TeamSeeder teamSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;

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

  @Test
  void assigns_a_task_with_13_queries() {
    final int advisorCount =
        FakerFactory.fromInstancio()
            .number().numberBetween(0, spaceMemberSeeder.getJdbcBatchSize());

    // populate DB with a space,task, team, and advisors
    final Space space = spaceSeeder.createSpace(UNLOCKED_SPACE_MODEL);
    final Task task = taskSeeder.createTask(space);
    final Team team = teamSeeder.createTeam(space, true);
    final Set<User> advisors =
        spaceMemberSeeder
            .createSpaceMembers(space, true, advisorCount).stream()
            .map(SpaceMember::getUser)
            .collect(Collectors.toSet());

    final AssignTaskCommand assignTaskCommand =
        TaskGenerator.generateAssignTaskCommand(task, team, advisors);

    clearContext();
    taskService.assignTask(assignTaskCommand);
    flushChanges();

    assertStatementCount(13);

    // [3 selects] fetch task, team, and advisors
    // [2 selects] domain logic checks
    // [1 select] [jpa] fetches next id for assignment
    // [1 select] fetch user information of advisors
    // [1 select] load team members user information for DTO //FIXME: this is not counted for some reason
    assertSelectCount(8);

    // [1 insert] [jpa] inserts the assignment
    // [1 insert] assignment created event -> into outbox table
    assertInsertCount(2);

    // [1 update] update advisors (activelyAdvisedTasksCount)
    // [1 update] [jpa] updates task to reference the assignment  //FIXME
    assertUpdateCount(2);

    // [1 delete] assignment created event -> from outbox table
    assertDeleteCount(1);
  }
}
