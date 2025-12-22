/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space;


import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class SpaceNameGenerator implements Generator<SpaceName> {

  @Override
  public SpaceName generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final String name = "[" + faker.number().digits(5) + "] " + faker.educator().course();
    return SpaceName.of(
        name.substring(0, Math.min(name.length(), SpaceName.MAX_TEXT_LENGTH)));
  }
}
