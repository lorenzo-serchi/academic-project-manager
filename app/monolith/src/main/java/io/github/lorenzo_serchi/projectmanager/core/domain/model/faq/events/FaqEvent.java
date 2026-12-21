/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;

public abstract sealed class FaqEvent extends AbstractDomainEvent<FaqIdExt>
    permits FaqCreated,
        FaqDraftedStatusChanged,
        FaqTombstoned,
        LabelAssignedToFaq,
        LabelRemovedFromFaq {

  FaqEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull FaqIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
