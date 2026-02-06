/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public final class FaqFactory extends DomainModelFactory {

  private FaqFactory() {}

  public static @Nonnull Faq.Builder initializeFaq(
      @Nonnull FaqQuestion question, @Nonnull FaqAnswer answer, @Nonnull Space space) {
    return Faq.newBuilder(FaqId.of(randomId()), question, answer, space);
  }
}
