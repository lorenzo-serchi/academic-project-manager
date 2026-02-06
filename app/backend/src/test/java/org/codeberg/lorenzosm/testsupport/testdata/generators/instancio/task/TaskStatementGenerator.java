/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task;

import static org.codeberg.lorenzosm.testsupport.testdata.FakerFactory.fromInstancio;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class TaskStatementGenerator implements Generator<TaskStatement> {

  @Override
  public TaskStatement generate(Random random) {
    final Faker faker = fromInstancio(random);
    return TaskStatement.of(faker.lorem().maxLengthSentence(TaskStatement.MAX_TEXT_LENGTH));
  }
}
