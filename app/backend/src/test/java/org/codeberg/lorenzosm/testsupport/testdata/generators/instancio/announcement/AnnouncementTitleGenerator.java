/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class AnnouncementTitleGenerator implements Generator<AnnouncementTitle> {

  @Override
  public AnnouncementTitle generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final int sentenceCount = faker.random()
        .nextInt(AnnouncementTitle.MAX_TEXT_LENGTH / 2, AnnouncementTitle.MAX_TEXT_LENGTH);
    return AnnouncementTitle.of(faker.lorem().maxLengthSentence(sentenceCount));
  }
}
