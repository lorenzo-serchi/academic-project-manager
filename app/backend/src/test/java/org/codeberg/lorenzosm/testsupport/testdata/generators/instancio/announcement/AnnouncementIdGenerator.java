/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class AnnouncementIdGenerator implements Generator<AnnouncementId> {

  @Override
  public AnnouncementId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return AnnouncementId.of(faker.internet().uuid());
  }
}
