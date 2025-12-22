/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class LabelNameGenerator implements Generator<LabelName> {

  @Override
  public LabelName generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final String name =  "[" + faker.number().digits(5) + "] " + faker.lebowski().character();

    return LabelName.of(
        name.substring(0, Math.min(name.length(), LabelName.MAX_TEXT_LENGTH)));
  }
}
