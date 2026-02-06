/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import java.util.HashSet;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.faq.FaqAnswerGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.faq.FaqIdGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.faq.FaqQuestionGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class FaqModels {

  public static final Model<Faq> FAQ_MODEL =
      Instancio.of(Faq.class)
          .supply(field(Faq::getFaqId), new FaqIdGenerator())
          .supply(field(Faq::getQuestion), new FaqQuestionGenerator())
          .supply(field(Faq::getAnswer), new FaqAnswerGenerator())
          .supply(field(Faq::isDrafted), random -> FakerFactory.fromInstancio(random).bool().bool())
          .supply(field(Faq::getLabels), () -> new HashSet<>())
          .set(field("labelCount"), 0)
          .toModel();
}
