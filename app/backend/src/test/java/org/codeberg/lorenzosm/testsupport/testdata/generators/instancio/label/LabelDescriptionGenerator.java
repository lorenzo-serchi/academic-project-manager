/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class LabelDescriptionGenerator implements Generator<LabelDescription> {

  @Override
  public LabelDescription generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final String description = faker.lebowski().quote();
    return LabelDescription.of(
        description.substring(
            0,
            Math.min(description.length(), LabelDescription.MAX_TEXT_LENGTH)));
  }
}
