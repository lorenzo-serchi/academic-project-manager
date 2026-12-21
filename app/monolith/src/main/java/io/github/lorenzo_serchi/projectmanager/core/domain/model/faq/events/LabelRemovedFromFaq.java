/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

public final class LabelRemovedFromFaq extends FaqEvent {

  final LabelIdExt labelId;

  LabelRemovedFromFaq(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull FaqIdExt aggregateId,
      @Nonnull LabelIdExt labelId) {
    super(id, timestamp, aggregateId);
    this.labelId = Objects.requireNonNull(labelId);
  }

  public @Nonnull LabelIdExt labelId() {
    return labelId;
  }
}
