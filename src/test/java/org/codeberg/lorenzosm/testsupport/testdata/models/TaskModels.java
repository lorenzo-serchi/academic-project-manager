/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import java.util.HashSet;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TaskGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task.TaskIdGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task.TaskStatementGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task.TaskTitleGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class TaskModels {

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see TaskGenerator
   */
  public static final Model<CreateTaskCommand> CREATE_TASK_COMMAND_MODEL =
      Instancio.of(CreateTaskCommand.class)
          .supply(field(CreateTaskCommand::title), new TaskTitleGenerator())
          .supply(field(CreateTaskCommand::statement), new TaskStatementGenerator())
          .supply(field(CreateTaskCommand::drafted),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see TaskGenerator
   */
  public static final Model<Task> TASK_MODEL =
      Instancio.of(Task.class)
          .supply(field(Task::getTaskId), new TaskIdGenerator())
          .supply(field(Task::getTitle), new TaskTitleGenerator())
          .supply(field(Task::getStatement), new TaskStatementGenerator())
          .supply(field(Task::isDrafted),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .supply(field("assignment"), () -> null)
          .supply(field(Task::getLabels), () -> new HashSet<>())
          .set(field("labelCount"), 0)
          .lenient() //FIXME why does Instancio throw an error otherwise?
          .toModel();

  private TaskModels() {}
}
