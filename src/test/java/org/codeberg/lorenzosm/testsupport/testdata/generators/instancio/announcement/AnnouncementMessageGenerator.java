/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class AnnouncementMessageGenerator implements Generator<AnnouncementMessage> {

  @Override
  public AnnouncementMessage generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return AnnouncementMessage.of(
        faker.lorem().maxLengthSentence(AnnouncementMessage.MAX_TEXT_LENGTH));
  }
}
