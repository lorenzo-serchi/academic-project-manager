/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;

public record GetFaqQuery(@Nonnull FaqId faqId) {

  public GetFaqQuery {
    Objects.requireNonNull(faqId);
  }
}
