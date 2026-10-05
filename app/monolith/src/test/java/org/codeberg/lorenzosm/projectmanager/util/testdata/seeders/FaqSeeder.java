/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.FaqGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.FaqModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class FaqSeeder {

  private final FaqGenerator faqGenerator;

  @Inject
  FaqSeeder(@Nonnull FaqGenerator faqGenerator) {
    this.faqGenerator = faqGenerator;
  }

  public @Nonnull Set<Faq> createFaqs(@Nonnull Space space, @Nonnull Set<Label> availableLabels) {
    return faqGenerator.generateFaqs(space, availableLabels, FaqModel.ofDefault());
  }
}
