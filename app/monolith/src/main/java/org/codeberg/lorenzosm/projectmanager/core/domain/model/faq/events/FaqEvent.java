/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;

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
