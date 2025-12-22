/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.team;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class TeamIdGenerator implements Generator<TeamId> {

  @Override
  public TeamId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return TeamId.of(faker.internet().uuid());
  }
}
