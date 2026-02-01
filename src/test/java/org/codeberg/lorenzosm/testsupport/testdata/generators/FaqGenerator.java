/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBefore;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.instancio.Instancio;
import org.instancio.Model;

public final class FaqGenerator {

  private FaqGenerator() {}

  public static @Nonnull Set<Faq> generateFaqs(
      @Nonnull Space space, @Nonnull Model<Faq> faqModel, int faqCount) {
    final Instant createdAt = randomAfterOrAt(space.getCreatedAt());
    return Instancio.ofSet(faqModel)
        .size(faqCount)
        .set(field(Faq::getSpace), space)
        .set(field(Faq::getCreatedAt), createdAt)
        .set(field(Faq::getModifiedAt), randomBefore(createdAt, Instant.now()))
        .create();
  }
}
