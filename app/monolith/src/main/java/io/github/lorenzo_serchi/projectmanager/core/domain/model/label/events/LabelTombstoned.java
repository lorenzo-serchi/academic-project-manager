/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

public final class LabelTombstoned extends LabelEvent {

  LabelTombstoned(@Nonnull String id, @Nonnull Instant timestamp, @Nonnull LabelIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
