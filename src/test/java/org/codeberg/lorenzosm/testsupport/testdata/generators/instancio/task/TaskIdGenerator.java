/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class TaskIdGenerator implements Generator<TaskId> {

  @Override
  public TaskId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return TaskId.of(faker.internet().uuid());
  }
}
