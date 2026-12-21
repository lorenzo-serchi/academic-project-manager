/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.AbstractDomainEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

public abstract sealed class LabelEvent extends AbstractDomainEvent<LabelIdExt>
    permits LabelCreated, LabelTombstoned {

  LabelEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull LabelIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
