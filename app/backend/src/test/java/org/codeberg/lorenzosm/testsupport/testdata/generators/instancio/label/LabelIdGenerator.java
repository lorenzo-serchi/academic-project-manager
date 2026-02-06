/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class LabelIdGenerator implements Generator<LabelId> {

  @Override
  public LabelId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return LabelId.of(faker.internet().uuid());
  }
}
