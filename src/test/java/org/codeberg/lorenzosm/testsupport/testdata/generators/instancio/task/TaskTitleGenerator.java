/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.task;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class TaskTitleGenerator implements Generator<TaskTitle> {

  @Override
  public TaskTitle generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final String name = "[" + faker.number().digits(5) + "] " + faker.app().name();
    return TaskTitle.of(
        name.substring(0, Math.min(name.length(), TaskTitle.MAX_TEXT_LENGTH)));
  }
}
