/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.spacemember;


import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class SpaceMemberIdGenerator implements Generator<SpaceMemberId> {

  @Override
  public SpaceMemberId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return SpaceMemberId.of(faker.internet().uuid());
  }
}
