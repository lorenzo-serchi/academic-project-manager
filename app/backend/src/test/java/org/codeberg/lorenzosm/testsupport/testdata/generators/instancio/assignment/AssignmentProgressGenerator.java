/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.assignment;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class AssignmentProgressGenerator implements Generator<AssignmentProgress> {

  @Override
  public AssignmentProgress generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return AssignmentProgress.of(faker.random().nextInt(0, 100).byteValue());
  }
}
