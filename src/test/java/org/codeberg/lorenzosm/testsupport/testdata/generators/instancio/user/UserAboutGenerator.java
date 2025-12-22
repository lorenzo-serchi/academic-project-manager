/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.user;

import static org.codeberg.lorenzosm.testsupport.testdata.FakerFactory.fromInstancio;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.user.UserAbout;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class UserAboutGenerator implements Generator<UserAbout> {

  @Override
  public UserAbout generate(Random random) {
    final Faker faker = fromInstancio(random);
    final int wordCount = UserAbout.MAX_TEXT_LENGTH / 2;
    final String about = faker.lorem().characters(wordCount, wordCount);
    return UserAbout.of(about);
  }
}
