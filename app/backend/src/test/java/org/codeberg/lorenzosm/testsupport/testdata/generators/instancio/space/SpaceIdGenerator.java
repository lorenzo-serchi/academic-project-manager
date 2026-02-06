/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class SpaceIdGenerator implements Generator<SpaceId> {

  @Override
  public SpaceId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return SpaceId.of(faker.internet().uuid());
  }
}
