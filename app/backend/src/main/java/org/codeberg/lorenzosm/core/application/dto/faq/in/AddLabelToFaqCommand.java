/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;

public record AddLabelToFaqCommand(@Nonnull FaqId faqId, @Nonnull LabelId labelId) {

  public AddLabelToFaqCommand {
    Objects.requireNonNull(faqId);
    Objects.requireNonNull(labelId);
  }
}
