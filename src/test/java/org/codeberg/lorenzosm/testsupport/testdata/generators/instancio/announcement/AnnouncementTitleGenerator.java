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
    final String name = faker.bojackHorseman().quotes();
    return AnnouncementTitle.of(
        name.substring(0, Math.min(name.length(), AnnouncementTitle.MAX_TEXT_LENGTH)));
  }
}
