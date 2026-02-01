/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.spacemember;

import static org.codeberg.lorenzosm.testsupport.testdata.FakerFactory.fromInstancio;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberAbout;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class SpaceMemberAboutGenerator implements Generator<SpaceMemberAbout> {

  @Override
  public SpaceMemberAbout generate(Random random) {
    final Faker faker = fromInstancio(random);
    return SpaceMemberAbout.of(faker.lorem().maxLengthSentence(SpaceMemberAbout.MAX_TEXT_LENGTH));
  }
}
