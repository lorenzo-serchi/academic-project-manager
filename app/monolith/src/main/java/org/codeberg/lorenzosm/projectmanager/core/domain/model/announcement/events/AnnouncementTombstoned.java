/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;

public final class AnnouncementTombstoned extends AnnouncementEvent {

  AnnouncementTombstoned(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull AnnouncementIdExt aggregateId) {
    super(id, timestamp, aggregateId);
  }
}
