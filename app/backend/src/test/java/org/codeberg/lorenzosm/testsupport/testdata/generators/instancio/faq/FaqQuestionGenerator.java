/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.faq;

import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class FaqQuestionGenerator implements Generator<FaqQuestion> {

  @Override
  public FaqQuestion generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    return FaqQuestion.of(faker.lorem().maxLengthSentence(FaqQuestion.MAX_TEXT_LENGTH));
  }
}
