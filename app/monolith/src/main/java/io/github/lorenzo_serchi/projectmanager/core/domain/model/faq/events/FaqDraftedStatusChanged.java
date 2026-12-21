/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;

public final class FaqDraftedStatusChanged extends FaqEvent {

  final boolean drafted;

  FaqDraftedStatusChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull FaqIdExt aggregateId,
      boolean drafted) {
    super(id, timestamp, aggregateId);
    this.drafted = drafted;
  }

  public boolean drafted() {
    return drafted;
  }
}
