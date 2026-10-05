/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.AbstractDomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;

public abstract sealed class LabelEvent extends AbstractDomainEvent<LabelIdExt>
    permits LabelCreated, LabelTombstoned {

  LabelEvent(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull LabelIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
