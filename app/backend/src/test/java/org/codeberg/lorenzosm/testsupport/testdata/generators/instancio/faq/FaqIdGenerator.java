/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.faq;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class FaqIdGenerator implements Generator<FaqId> {

  @Override
  public FaqId generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return FaqId.of(faker.internet().uuid());
  }
}
