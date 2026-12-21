/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;

public final class FaqFactory extends DomainModelFactory {

  private FaqFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Faq.Builder newFaqBuilder(
      @Nonnull FaqQuestion question,
      @Nonnull FaqAnswer answer,
      @Nonnull Space space,
      @Nonnull Instant now) {
    return Faq.newBuilder(FaqIdExt.of(randomId()), question, answer, space, now);
  }
}
