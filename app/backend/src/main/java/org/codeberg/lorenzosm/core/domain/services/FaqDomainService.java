/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqException;
import org.codeberg.lorenzosm.core.domain.model.label.Label;

@Dependent
public class FaqDomainService {

  public void addLabel(@Nonnull Faq faq, @Nonnull Label label) {
    if (faq.getSpace().equals(label.getSpace())) {
      throw FaqException.ofLabelAndFaqHaveDifferentSpace();
    }
    faq.addLabel(label);
  }
}
