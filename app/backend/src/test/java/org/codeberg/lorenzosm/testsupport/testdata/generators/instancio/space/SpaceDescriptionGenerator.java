/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space;

import static org.codeberg.lorenzosm.testsupport.testdata.FakerFactory.fromInstancio;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class SpaceDescriptionGenerator implements Generator<SpaceDescription> {

  @Override
  public SpaceDescription generate(Random random) {
    final Faker faker = fromInstancio(random);
    return SpaceDescription.of(faker.lorem().maxLengthSentence(SpaceDescription.MAX_TEXT_LENGTH));
  }
}
