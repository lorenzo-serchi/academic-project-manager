/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.user;

import static org.codeberg.lorenzosm.testsupport.testdata.FakerFactory.fromInstancio;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.user.UserSummary;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class UserSummaryGenerator implements Generator<UserSummary> {

  @Override
  public UserSummary generate(Random random) {
    final Faker faker = fromInstancio(random);
    final int wordCount = UserSummary.MAX_TEXT_LENGTH / 2;
    final String about = faker.lorem().characters(wordCount, wordCount);
    return UserSummary.of(about);
  }
}
